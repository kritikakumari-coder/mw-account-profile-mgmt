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
			List<GetCustomerHistoryRespDTO> resp = new ArrayList<>();
			ResponseDTO response = customerProfileRepository.findFirstByAgentIdAndSearchText(agentId,
					searchDto.getSearchText(), pageable);
			List<CustomerProfile> customerList = this.webClient.getInstances(response, CustomerProfile.class);

			if (CollectionUtils.isNotEmpty(customerList)) {
				log.info("RequestId:{} , no of customers onboarded by agent  :{} is : {}", requestId, agentId,
						customerList.size());
				for (CustomerProfile profile : customerList) {
					String acountStatus = null;
					ProfileLock activationStatus = getProfileStatus(api, requestId, profile);
					if (ProfileLock.getActiveCases().contains(activationStatus)) {
						acountStatus = ApplicationConstants.ACTIVE;
					} else {
						acountStatus = ApplicationConstants.INACTIVE;
					}
					String mobile = getMobileNo(profile.getMobile());
					GetCustomerHistoryRespDTO customer = GetCustomerHistoryRespDTO.builder().name(profile.getFullName())
							.mobile(mobile).acountStatus(acountStatus)
							.customerRegistrationDate(DateUtility.getLongFromTimestamp(profile.getCreatedTimestamp()))
							.build();
					resp.add(customer);
				}
				if (response != null) {
					return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, resp, response.getPageData());
				} else
					return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, resp);
			}
			log.info("No customer Found with given filter");

			return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE, resp);

		} catch (Exception ex) {
			log.error("RequestId:{} , Error while getCustomerByAgent : {}", requestId, ex.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	public ProfileLock getProfileStatus(String api, Long requestId, CustomerProfile customerProfile) {
		Long customerId = null;
		try {

			ProfileLock profileStatus = ProfileLock.ACTIVE;
			if (customerProfile != null) {
				customerProfile.getCustomerId();
				log.info(LoggerConstants.LOG_PREFIX + " getProfileStatus method STARTED for customerId :{}", api,
						requestId, customerId, customerId);

				log.info(ApplicationConstants.LOG_PREFIX + " Customer KYC found for customerId :: {}", api, requestId,
						customerId, customerId);
				CustomerKyc kycInstance = customerKycRepository
						.findFirstByCustomerIdOrderByCreationDateTimeDesc(customerId);
				if (kycInstance != null && KycStatus.PENDING.equals(kycInstance.getKycStatus())) {
					profileStatus = ProfileLock.INACTIVE_KYCPENDING;
				}
				List<LockingGrid> lockList = lockGridRepository
						.findAllByCustomerIdOrderByCreationTimestampDesc(customerId);
				for (LockingGrid grid : lockList) {
					if (grid.getProfileLock() != null && grid.getProfileLock() != ProfileLock.ACTIVE) {
						profileStatus = grid.getProfileLock();
						break;
					}
				}

			} else if (customerProfile == null || Boolean.TRUE.equals(customerProfile.getIsDeleted())) {
				return ProfileLock.DEREGISTERED;
			}
			log.info(LoggerConstants.LOG_PREFIX + " Profile final status :: {}", api, requestId, customerId,
					profileStatus);
			return profileStatus;
		} catch (Exception e) {
			log.error(LoggerConstants.LOG_PREFIX + ", Errors while processing getProfileStatus method. Exception {}",
					api, requestId, customerId, e.getMessage());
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
