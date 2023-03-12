package com.finnomo.mw.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.MobileEmailUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRetryRequestDetail;
import com.finnomo.mw.model.CustomerRetryRequestDetail.Type;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerRetryRequestDetailRepository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class ProfileService {

	@Value("${max.mobile.update.count}")
	private Integer updateMaxMobileCount;
	@Value("${max.email.update.count}")
	private Integer updateMaxEmailCount;

	@Autowired
	private LockingGridRepository lockingGridRepository;

	@Autowired
	private CustomerRetryRequestDetailRepository customerRetryRequestDetailRepository;

	public ResponseDTO updateMobileEmail(HttpServletRequest request, @Valid MobileEmailUpdateDTO mobileEmailUpdateDTO) {

//		validateUpdateMobileEmailRequest(request, mobileEmailUpdateDTO);
		log.info("validateUpdateMobileEmailRequest() validated successfully");

		CustomerProfile profile = mobileEmailUpdateDTO.getCustomerProfile();
		Utility.setUserType(request, profile.getUserType());

		return checkAndUpdateRetryRequest(request, mobileEmailUpdateDTO);
	}

	/**
	 * @param request
	 * @param mobileEmailUpdateDTO
	 */
	private ResponseDTO checkAndUpdateRetryRequest(HttpServletRequest request,
			@Valid MobileEmailUpdateDTO mobileEmailUpdateDTO) {
		log.info("checkAndUpdateRetryRequest(), mobileEmailUpdateDTO: {}", mobileEmailUpdateDTO);
		ResponseDTO responseDto = null;
		if (StringUtils.isNotBlank(mobileEmailUpdateDTO.getMobile())) {
			updateRetryRequestCounter(mobileEmailUpdateDTO.getCustomerId(), Type.MOBILE, updateMaxMobileCount);
			log.info("mobile RetryRequestCounter Done for customerId: ", mobileEmailUpdateDTO.getCustomerId());
			responseDto = updateMobile(request, mobileEmailUpdateDTO);
		}

		if (StringUtils.isNotBlank(mobileEmailUpdateDTO.getEmail())) {
			updateRetryRequestCounter(mobileEmailUpdateDTO.getCustomerId(), Type.EMAIL, updateMaxEmailCount);
			log.info("email RetryRequestCounter Done for customerId: ", mobileEmailUpdateDTO.getCustomerId());
			responseDto = updateEmail(request, mobileEmailUpdateDTO);
		}

		return responseDto;
	}

	/**
	 * @param request
	 * @param mobileEmailUpdateDTO
	 * @return
	 */
	private ResponseDTO updateEmail(HttpServletRequest request, @Valid MobileEmailUpdateDTO mobileEmailUpdateDTO) {
		CustomerProfile profile = mobileEmailUpdateDTO.getCustomerProfile();
		String oldEmail = profile.getEmail();
		profile.setEmail(mobileEmailUpdateDTO.getEmail());
		if (UserType.CUSTOMER.equals(profile.getUserType())) {
			log.info("updating email for Customer in CustomerProfile and UserDetail");
//			getFromCore
			UserDetail userDetail = UserDetail.builder().build();
			userDetail.setEmail(mobileEmailUpdateDTO.getEmail());
//			Call Core to save OrgDetail
		} else if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			log.info("updating email for Organisation in CustomerProfile and OrgDetail");
//			getFromCore
			OrganizationDetails orgDetail = OrganizationDetails.builder().build();
			orgDetail.setNotificationEmail(mobileEmailUpdateDTO.getEmail());
//			Call Core to save OrgDetail
		}

//		Call Core To Save
//		customerProfileRepo.saveAndFlush(profile);
//		Send Notification
//		responseDTOBuilder.sendUpdateMobileSmsEmails(requestId, profile, orgMobileAndEmailUpdateDTO.getOrgMobile(),
//				EngagementConstants.SUCCESS_ORGANISATION_MOBILE_UPDATE, oldMobile);
		return null;
	}

	/**
	 * @param request
	 * @param mobileEmailUpdateDTO
	 * @return
	 */
	private ResponseDTO updateMobile(HttpServletRequest request, MobileEmailUpdateDTO mobileEmailUpdateDTO) {
		CustomerProfile profile = mobileEmailUpdateDTO.getCustomerProfile();
		String oldMobile = profile.getMobile();
		profile.setMobile(mobileEmailUpdateDTO.getMobile());
		if (UserType.CUSTOMER.equals(profile.getUserType())) {
			log.info("updating mobile for Customer in CustomerProfile and UserDetail");
//			getFromCore
			UserDetail userDetail = UserDetail.builder().build();
			userDetail.setMobile(mobileEmailUpdateDTO.getEmail());
//			Call Core to save OrgDetail
		}

//		Call Core To Save
//		customerProfileRepo.saveAndFlush(profile);
//		Send Notification
//		responseDTOBuilder.sendUpdateMobileSmsEmails(requestId, profile, orgMobileAndEmailUpdateDTO.getOrgMobile(),
//				EngagementConstants.SUCCESS_ORGANISATION_MOBILE_UPDATE, oldMobile);
		return null;
	}

	private void updateRetryRequestCounter(Long customerId, Type type, int maxCount) {
		Timestamp startDate = DateUtility.getTimeStampFromDayCount(-1);
		int sendCount = 0;
		CustomerRetryRequestDetail retryRequestDetails = customerRetryRequestDetailRepository
				.findByCustomerIdAndCreatedOnGreaterThanEqualAndType(customerId, startDate, type);
		if (retryRequestDetails == null || retryRequestDetails.getSendCount() < maxCount) {

			if (retryRequestDetails == null) {
				sendCount = 1;
				retryRequestDetails = CustomerRetryRequestDetail.builder().customerId(customerId).type(type).build();
			} else {
				sendCount = retryRequestDetails.getSendCount() + 1;
			}
		} else {
			log.info("updateRetryRequestCounter() fails, retry exced for customerId: {}, type: {}, maxCount: {}",
					customerId, type, maxCount);
			throw new ValidationException(ResponseCodeConstant.VERIFY_REQUEST_EXCEED);
		}
		retryRequestDetails.setSendCount(sendCount);
		customerRetryRequestDetailRepository.save(retryRequestDetails);
	}

	/*
	 * private void validateUpdateMobileEmailRequest(HttpServletRequest request,
	 * MobileEmailUpdateDTO mobileEmailUpdateDTO) {
	 * 
	 * if (mobileEmailUpdateDTO.getCustomerId() == null ||
	 * mobileEmailUpdateDTO.getCustomerId() == 0) {
	 * log.info("validateUpdateMobileEmailRequest(), fails, Missing CustomerId");
	 * throw new ValidationException(ResponseCodeConstant.MISSING_CUSTOMER_ID); }
	 * 
	 * if (StringUtils.isAllBlank(mobileEmailUpdateDTO.getMobile(),
	 * mobileEmailUpdateDTO.getEmail())) { log.
	 * info("validateUpdateMobileEmailRequest() fails, missing Mobile and email both"
	 * ); throw new
	 * ValidationException(ResponseCodeConstant.UPDATE_MOBILE_EMAIL_FAILURE); }
	 * 
	 * CustomerProfile profile = CustomerProfile.builder().build(); // fetch from
	 * core if (profile == null) { log.
	 * info("validateUpdateMobileEmailRequest() fails, No profile for customerId: {}"
	 * , mobileEmailUpdateDTO.getCustomerId()); throw new
	 * ValidationException(ResponseCodeConstant.FAILURE_CODE); }
	 * 
	 * if (Boolean.FALSE.equals(profile.getIsEnabled()) || (profile.getQcbStatus()
	 * != null && profile.getQcbStatus().equals("PENDING"))) { log.
	 * info("validateUpdateMobileEmailRequest() fails, Inactive Account for customerId: {}"
	 * , mobileEmailUpdateDTO.getCustomerId()); throw new
	 * ValidationException(ResponseCodeConstant.INACTIVE_ACCOUNT); }
	 * 
	 * if (!profile.getAmlDisplayStatus().equals(AmlDisplayStatus.PENDING)) {
	 * LockingGrid lockingGrid =
	 * lockingGridRepository.findFirstByCustomerId(profile.getCustomerId()); if
	 * (lockingGrid != null && lockingGrid.getProfileLock() != null &&
	 * !ProfileLock.ACTIVE.equals(lockingGrid.getProfileLock())) {
	 * log.info("validateUpdateMobileEmailRequest() fails, Locked Account"); throw
	 * new ValidationException(ResponseCodeConstant.INACTIVE_ACCOUNT); } }
	 * 
	 * validateMobileEmailUniqueness(mobileEmailUpdateDTO);
	 * 
	 * mobileEmailUpdateDTO.setCustomerProfile(profile);
	 * 
	 * }
	 */

	/**
	 * @param mobileEmailUpdateDTO
	 */
	private void validateMobileEmailUniqueness(MobileEmailUpdateDTO mobileEmailUpdateDTO) {

		UserType userType = mobileEmailUpdateDTO.getCustomerProfile().getUserType();
		UserSubType userSubType = mobileEmailUpdateDTO.getCustomerProfile().getUserSubType();
		String mobile = mobileEmailUpdateDTO.getMobile();
		String email = mobileEmailUpdateDTO.getEmail();
		if (StringUtils.isBlank(mobile)) {
			if (!ValidatorUtility.isValidMsisdn(mobile)) {
				log.info("mobileCheck(), Invalid Mobile: {}", mobile);
				throw new ValidationException(ResponseCodeConstant.INVALID_MSISDN_CODE);
			}

			if (mobile.equalsIgnoreCase(mobileEmailUpdateDTO.getCustomerProfile().getMobile())) {
				log.info("mobileCheck(), same mobile Number:");
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

			CustomerProfile profile = null; // Call Core to search by Mobile, userType, userSubType
			if (profile != null) {
				log.info("mobileCheck(), User already exists with New Mobile: {}", mobile);
				throw new ValidationException(ResponseCodeConstant.MOBILE_LINKED_TO_OTHER_ACCOUNT);
			}
		}
		if (StringUtils.isBlank(email)) {
			if (!ValidatorUtility.isValidEmail(email)) {
				log.info("emailCheck(), Invalid email: {}", email);
				throw new ValidationException(ResponseCodeConstant.INVALID_EMAIL_CODE);
			}

			if (email.equalsIgnoreCase(mobileEmailUpdateDTO.getCustomerProfile().getEmail())) {
				log.info("emailCheck(), same Email:");
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

			CustomerProfile profile = null; // Call Core to search by Email, userType, userSubType
			if (profile != null) {
				log.info("emailCheck(), User already exists with New Email: {}", email);
				throw new ValidationException(ResponseCodeConstant.EMAIL_ALREDY_EXISTS_CODE);
			}
		}

	}

}
