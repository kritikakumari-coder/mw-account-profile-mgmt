/**
 * 
 */
package com.finnomo.mw.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.GetCustomerHistoryDTO;
import com.finnomo.mw.dto.GetCustomerHistoryRespDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.service.CustomerHistoryService;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.MaskUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class CustomerHistoryServiceImpl implements CustomerHistoryService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private LockingGridRepository lockGridRepository;
	@Autowired
	private CustomerKycRepository customerKycRepository;

	@Value("${ekyc.cust.reg.mobile.masked}")
	private boolean isMobileMasked;
	@Value("${ekyc.cust.reg.mobile.masked.digits}")
	private int maskedDigits;
	@Autowired
	private WebClientUtility webClient;

	public ResponseDTO findFirstProfileByMobile(Long requestId, String mobile) {

		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		UserType userType = Utility.getUserType(request);
		UserSubType userSubType = Utility.getUserSubType(request);

		log.info("RequestId:{} , findFirstProfileByMobile :{} ", requestId, mobile);

		CustomerProfile profile = customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType(mobile, userType,
				userSubType);
		log.info(ApplicationConstants.REQUESTID_CUSTOMER_PROFILE_LOG_PREFIX, requestId, profile);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, profile);
	}

	@Override
	public ResponseDTO getCustomerByAgent(HttpServletRequest request, GetCustomerHistoryDTO searchDto,
			Pageable pageable, String api) {
		Long requestId = Utility.getRequestId(request);
		Long agentId = Utility.getAgentId(request);

		try {
			log.info(LoggerConstants.LOG_PREFIX + " getCustomerByAgent method STARTED for agentId :{}", api, requestId,
					agentId);

			List<GetCustomerHistoryRespDTO> resp = new ArrayList<>();
			ResponseDTO response = customerProfileRepository.findFirstByAgentIdAndSearchText(agentId,
					searchDto.getSearchText(), pageable);

			if (response == null) {
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE, resp);
			}

			List<CustomerProfile> customerList = this.webClient.getInstances(response, CustomerProfile.class);

			if (CollectionUtils.isEmpty(customerList)) {
				log.info("No customer Found with given filter");
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE, resp);
			}

			log.info("RequestId:{} , no of customers onboarded by agent  :{} is : {}", requestId, agentId,
					customerList.size());

			for (CustomerProfile profile : customerList) {
				String acountStatus = getProfileAccountStatus(api, requestId, profile);
				String mobile = getMobileNo(profile.getMobile());

				GetCustomerHistoryRespDTO customer = GetCustomerHistoryRespDTO.builder().name(profile.getFullName())
						.mobile(mobile).acountStatus(acountStatus)
						.customerRegistrationDate(DateUtility.getLongFromTimestamp(profile.getCreatedTimestamp()))
						.build();

				resp.add(customer);
			}

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, resp, response.getPageData());
		} catch (Exception ex) {
			log.error("RequestId:{} , Error while getCustomerByAgent : {}", requestId, ex.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private String getProfileAccountStatus(String api, Long requestId, CustomerProfile profile) {
		ProfileLock activationStatus = getProfileStatus(api, requestId, profile);

		if (ProfileLock.getActiveCases().contains(activationStatus)) {
			return ApplicationConstants.ACTIVE;
		} else {
			return ApplicationConstants.INACTIVE;
		}
	}

	public ProfileLock getProfileStatus(String api, Long requestId, CustomerProfile customerProfile) {
		try {
			Long customerId = customerProfile != null ? customerProfile.getCustomerId() : null;
			if (customerId == null) {
				log.error(LoggerConstants.LOG_PREFIX + " Customer ID is null", api, requestId);
				return ProfileLock.DEREGISTERED;
			}

			log.info(LoggerConstants.LOG_PREFIX + " getProfileStatus method STARTED for customerId :{}", api, requestId,
					customerId);

			if (Boolean.TRUE.equals(customerProfile.getIsDeleted())) {
				return ProfileLock.DEREGISTERED;
			}

			CustomerKyc kycInstance = customerKycRepository
					.findFirstByCustomerIdOrderByCreationDateTimeDesc(customerId);
			log.info(ApplicationConstants.LOG_PREFIX + " Customer KYC found for customerId :: {}", api, requestId,
					customerId);
			if (kycInstance != null && KycStatus.PENDING.equals(kycInstance.getKycStatus())) {
				return ProfileLock.INACTIVE_KYCPENDING;
			}
			else if (kycInstance==null || !(KycStatus.SUCCESS.equals(kycInstance.getKycStatus()) 
					|| KycStatus.APPROVED.equals(kycInstance.getKycStatus()))) {
				log.info("No KYC found found for customerId: {}", customerProfile.getCustomerId());
				if(UserSubType.LEAD.equals(customerProfile.getUserSubType())){
					return ProfileLock.INACTIVE_LEAD;
				}
			}

			List<LockingGrid> lockList = lockGridRepository.findAllByCustomerIdOrderByCreationTimestampDesc(customerId);
			ProfileLock profileStatus = ProfileLock.ACTIVE;
			for (LockingGrid grid : lockList) {
				if (grid.getProfileLock() != null && grid.getProfileLock() != ProfileLock.ACTIVE) {
					profileStatus = grid.getProfileLock();
					break;
				}
			}
			

			log.info(LoggerConstants.LOG_PREFIX + " Profile final status :: {}", api, requestId, customerId,
					profileStatus);
			return profileStatus;
		} catch (Exception e) {
			log.error(LoggerConstants.LOG_PREFIX + ", Errors while processing getProfileStatus method. Exception {}",
					api, requestId, e.getMessage());
			return null;
		}
	}

	private String getMobileNo(String mobile) {
		if (isMobileMasked) {
			return MaskUtility.getMaskedMobileNumber(mobile, maskedDigits);
		}
		return mobile;
	}

}
