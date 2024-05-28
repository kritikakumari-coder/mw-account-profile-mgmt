package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalUpdateRequestDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.TerminalCategory;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.MWLockingGrid;
import com.finnomo.mw.model.TerminalDetails;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.model.UserDetail.UserDetailType;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.MWLockingGridRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TerminalUpdateServiceImpl implements TerminalUpdateService {
	
	@Autowired
	private CustomerProfileRepository customerProfileRepo;
	
	@Autowired
	private TerminalRepository terminalRepository;
	
	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	
	@Autowired
	private MWLockingGridRepository mwLockingGridRepository;
	
	@Autowired
	private EventLockService eventLockService;
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO updateTerminal(HttpServletRequest request, @Valid TerminalUpdateRequestDTO terminalUpdateDTO) {
		Map<String, Object> updateTerminalParamMap = new HashMap<>();
		Long requestId = null;
		try {
			requestId = Utility.getRequestId(request);
			Optional<TerminalDetails> terminal = Optional.ofNullable(terminalRepository.findByTerminalId(terminalUpdateDTO.getTerminalId()));			
			if (!terminal.isPresent()) {
				log.info(ApplicationConstants.LOG_PREFIX, " No Terminal available for TerminalId :{} ", terminalUpdateDTO.getTerminalId(),
						null, requestId);
				return responseDTOBuilder.build(ResponseCodeConstant.NO_ACTIVE_TERMINAL_FOUND_CODE);
			}
			TerminalDetails terminalDetails = terminal.get();
			CustomerProfile customerProfile = customerProfileRepo.findByCustomerId(terminalDetails.getStoreId());
			CustomerAuth auth = null;
			List<MWLockingGrid> lockGrid = null;
			log.info("RequestId:{} ", requestId);

			
			List<UserDetail> userDetails =  userDetailRepository.findByCustomerId(terminalDetails.getStoreId());
			
			for (UserDetail userDetail : userDetails) {

				if (!StringUtils.isBlank(userDetail.getUsername())
						&& userDetail.getUsername().equals(terminalDetails.getUserName())
						&& userDetail.getLoginType().equals(UserDetailType.POS_USER)) {
					auth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
				}
			}

			if (terminalUpdateDTO.getStatus() != null
					&& !StringUtils.isBlank(terminalUpdateDTO.getStatus().toString())){
				if (StringUtils.equals(terminalUpdateDTO.getStatus().toString(),
						Status.ACTIVE.name())) {
					updateTerminalParamMap.put(ApplicationConstants.STATUS, ApplicationConstants.Status.ACTIVE);
					if(auth!=null) {
						Map<String, Object> updateParamMap = new HashMap<>();
						updateParamMap.put(ApplicationConstants.IS_ENABLED, true);
						updateParamMap.put(ApplicationConstants.UPDATE_TIMESTAMP, DateUtility.getCurrentTimeStamp());
						updateParamMap.put(ApplicationConstants.FAILED_ATTEMPT_COUNTER, 0);
						updateParamMap.put(ApplicationConstants.TEMP_LOCK_TIMESTAMP, null);
						updateParamMap.put(ApplicationConstants.TEMP_LOCK_COUNTER, 0);
						updateParamMap.put(ApplicationConstants.PERMANENT_LOCK_TIMESTAMP, null);
						updateParamMap.put(ApplicationConstants.ACCOUNT_LOCK_TYPE, null);
						customerAuthRepository.update(updateParamMap,auth.getCustomerAuthId());
					}
					lockGrid = mwLockingGridRepository
							.findAllByCustomerId(terminalDetails.getStoreId());
					if (lockGrid != null && !lockGrid.isEmpty()) {
						mwLockingGridRepository.deleteAll(lockGrid);
						log.info("RequestId:{}, unlock completed", requestId);
					}
				} else if (StringUtils.equals(terminalUpdateDTO.getStatus().toString(),
						Status.INACTIVE.name())) {
					updateTerminalParamMap.put(ApplicationConstants.STATUS, ApplicationConstants.Status.INACTIVE);
					if(auth !=null) {
						Map<String, Object> updateParamMap = new HashMap<>();				
						updateParamMap.put(ApplicationConstants.IS_ENABLED, false);
						updateParamMap.put(ApplicationConstants.UPDATE_TIMESTAMP, DateUtility.getCurrentTimeStamp());
						customerAuthRepository.update(updateParamMap,auth.getCustomerAuthId());		
					}

				}
			}
			if (!StringUtils.isBlank(terminalUpdateDTO.getTerminalName())
					&& !StringUtils.equals(terminalUpdateDTO.getTerminalName(), terminalDetails.getTerminalName())) {
				updateTerminalParamMap.put(ApplicationConstants.TERMINAL_NAME, terminalUpdateDTO.getTerminalName());
			}

			if (!StringUtils.equals(terminalUpdateDTO.getSsmAddress(), terminalDetails.getSsmAddress())) {
				updateTerminalParamMap.put(ApplicationConstants.SSM_ADDRESS, terminalUpdateDTO.getSsmAddress());
			}

			if (!StringUtils.isBlank(terminalUpdateDTO.getSsmCoordinates()) && !StringUtils
					.equals(terminalUpdateDTO.getSsmCoordinates(), terminalDetails.getSsmCoordinates())) {
				updateTerminalParamMap.put(ApplicationConstants.SSM_COORDINATES, terminalUpdateDTO.getSsmCoordinates());
			}
			if (!StringUtils.isBlank(terminalUpdateDTO.getSsmLatitude())
					&& !StringUtils.equals(terminalUpdateDTO.getSsmLatitude(), terminalDetails.getSsmLatitude())) {
				updateTerminalParamMap.put(ApplicationConstants.SSM_LATITUDE, terminalUpdateDTO.getSsmLatitude());
			}
			if (!StringUtils.isBlank(terminalUpdateDTO.getSsmLongitude())
					&& !StringUtils.equals(terminalUpdateDTO.getSsmLongitude(), terminalDetails.getSsmLongitude())) {
				updateTerminalParamMap.put(ApplicationConstants.SSM_LONGITUDE, terminalUpdateDTO.getSsmLongitude());
			}

			if (terminalUpdateDTO.getTerminalCategory() != null
					&& !StringUtils.isBlank(terminalUpdateDTO.getTerminalCategory().toString())) {
				updateTerminalParamMap.put(ApplicationConstants.TERMINAL_CATEGORY, terminalUpdateDTO.getTerminalCategory());
			}

			if (!StringUtils.isBlank(terminalUpdateDTO.getUserName()) && terminalDetails.getUserName() == null
					&& !StringUtils.isBlank(terminalUpdateDTO.getEncPassword())
					&& (TerminalCategory.POS.equals(terminalUpdateDTO.getTerminalCategory())
							|| TerminalCategory.POS.equals(terminalDetails.getTerminalCategory()))) {
				String password = Utility.getEncodedPassword(request, terminalUpdateDTO.getEncPassword());
				log.info("EncodedPassword : {} ",password);
				if(StringUtils.isBlank(password))
					return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
				updateTerminalParamMap.put(ApplicationConstants.TERMINAL_USERNAME, terminalUpdateDTO.getUserName());

				CustomerAuth customerAuth = CustomerAuth.builder().isEnabled(true)
						.createdOn(new Timestamp(System.currentTimeMillis()))
						.updateTimestamp(new Timestamp(System.currentTimeMillis()))
						.registrationMode(Channel.WEB.toString()).username(terminalUpdateDTO.getUserName())
						.password(password).build();

				UserDetail userdetail = UserDetail.builder()
						.customerId(terminalDetails.getStoreId())
						.username(terminalUpdateDTO.getUserName()).loginType(UserDetailType.POS_USER)
						.userSubType(customerProfile.getUserSubType())
						.userType(customerProfile.getUserType()).build();

				userdetail = userDetailRepository.saveCore(userdetail);
				customerAuth.setUserDetailId(userdetail.getUserDetailId());
				customerAuthRepository.save(customerAuth);

			}

			if (!StringUtils.isBlank(terminalUpdateDTO.getEncPassword()) && terminalDetails.getUserName() != null) {
//				CustomerAuth customerAuth = customerAuthRepository.findByCustomerId(terminalDetails.getStoreId());
				String password = Utility.getEncodedPassword(request, terminalUpdateDTO.getEncPassword());
				log.info("EncodedPassword : {} ",password);
				if(StringUtils.isBlank(password))
					return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
				Map<String, Object> updateParamMap = new HashMap<>();
				updateParamMap.put(ApplicationConstants.PASSWORD, password);
				updateParamMap.put(ApplicationConstants.UPDATE_TIMESTAMP, DateUtility.getCurrentTimeStamp());				
				customerAuthRepository.update(updateParamMap, auth.getCustomerAuthId());
			}

			if (terminalUpdateDTO.getIsLoginEnable() != null && !terminalUpdateDTO.getIsLoginEnable()) {
				CustomerAuth customerAuth = customerAuthRepository.findByCustomerId(terminalDetails.getStoreId());
				Map<String, Object> updateParamMap = new HashMap<>();
				updateParamMap.put(ApplicationConstants.IS_ENABLED, false);
				updateParamMap.put(ApplicationConstants.UPDATE_TIMESTAMP, DateUtility.getCurrentTimeStamp());				
				customerAuthRepository.update(updateParamMap, customerAuth.getCustomerAuthId());
			}

			updateTerminalParamMap.put(ApplicationConstants.LAST_UPDATED_DATE, DateUtility.getCurrentTimeStamp());
			
			//changes for CR179A
			if (terminalUpdateDTO.getEnableRefund() != null
					&& !terminalDetails.getEnableRefund().equals(terminalUpdateDTO.getEnableRefund())) {
				updateTerminalParamMap.put(ApplicationConstants.ENABLE_REFUND, terminalUpdateDTO.getEnableRefund());
			}
			
			if (!StringUtils.isBlank(terminalUpdateDTO.getPosDeviceId())
					&& !StringUtils.equals(terminalUpdateDTO.getPosDeviceId(), terminalDetails.getPosDeviceId())) {
				updateTerminalParamMap.put(ApplicationConstants.POS_DEVICE_ID, terminalUpdateDTO.getPosDeviceId());
			}
			
			if (!StringUtils.isBlank(terminalUpdateDTO.getSimNumber())
					&& !StringUtils.equals(terminalUpdateDTO.getSimNumber(), terminalDetails.getSimNumber())) {
				updateTerminalParamMap.put(ApplicationConstants.SIM_NUMBER, terminalUpdateDTO.getSimNumber());
			}
			
			if (terminalDetails.getPosModel() == null || terminalUpdateDTO.getPosModel() != null && !StringUtils
					.equals(terminalUpdateDTO.getPosModel().toString(), terminalDetails.getPosModel().toString())) {
				updateTerminalParamMap.put(ApplicationConstants.POS_MODEL, terminalUpdateDTO.getPosModel());
			}
			
			if (!StringUtils.isBlank(terminalUpdateDTO.getMsisdn())
					&& !StringUtils.equals(terminalUpdateDTO.getMsisdn(), terminalDetails.getMsisdn())) {
				updateTerminalParamMap.put(ApplicationConstants.MSISDN,
						terminalUpdateDTO.getMsisdn() == null ? null : terminalUpdateDTO.getMsisdn());
			}
			
			if (terminalUpdateDTO.getCashInPOS() != null
					&& !terminalDetails.getCashInPOS().equals(terminalUpdateDTO.getCashInPOS())) {
				updateTerminalParamMap.put(ApplicationConstants.CASH_IN_POS,
						terminalUpdateDTO.getCashInPOS() == null ? null : terminalUpdateDTO.getCashInPOS());
			}
			
			if (terminalUpdateDTO.getCustomerPaymentPOS() != null
					&& !terminalDetails.getCustomerPaymentPOS().equals(terminalUpdateDTO.getCustomerPaymentPOS())) {
				updateTerminalParamMap.put(ApplicationConstants.CUSTOMER_PAYMENT_POS,
						terminalUpdateDTO.getCustomerPaymentPOS() == null ? null : terminalUpdateDTO.getCustomerPaymentPOS());
			}
			
			terminalRepository.update(updateTerminalParamMap,terminalDetails.getTerminalId());
			log.info(ApplicationConstants.LOG_PREFIX, " Status {} for TerminalId :{} and TerminalName :{}",
					requestId, terminalDetails.getTerminalId(), terminalUpdateDTO.getStatus(),
					terminalUpdateDTO.getTerminalId(), terminalUpdateDTO.getTerminalName());

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		} catch (Exception e) {
			log.info(ApplicationConstants.LOG_PREFIX, " Error occured for TerminalId :{} with msg: {}", requestId,
					null, terminalUpdateDTO.getTerminalId(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}	

}
