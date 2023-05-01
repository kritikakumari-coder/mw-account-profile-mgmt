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
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRetryRequestDetail;
import com.finnomo.mw.model.CustomerRetryRequestDetail.Type;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerRetryRequestDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.Utility;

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
			responseDto = updateMobile(mobileEmailUpdateDTO);
		}

		if (StringUtils.isNotBlank(mobileEmailUpdateDTO.getEmail())) {
			updateRetryRequestCounter(mobileEmailUpdateDTO.getCustomerId(), Type.EMAIL, updateMaxEmailCount);
			log.info("email RetryRequestCounter Done for customerId: ", mobileEmailUpdateDTO.getCustomerId());
			responseDto = updateEmail(mobileEmailUpdateDTO);
		}

		return responseDto;
	}

	/**
	 * @param request
	 * @param mobileEmailUpdateDTO
	 * @return
	 */
	private ResponseDTO updateEmail(@Valid MobileEmailUpdateDTO mobileEmailUpdateDTO) {
		CustomerProfile profile = mobileEmailUpdateDTO.getCustomerProfile();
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
			}
		return null;
	}

	/**
	 * @param request
	 * @param mobileEmailUpdateDTO
	 * @return
	 */
	private ResponseDTO updateMobile(MobileEmailUpdateDTO mobileEmailUpdateDTO) {
		CustomerProfile profile = mobileEmailUpdateDTO.getCustomerProfile();
		profile.setMobile(mobileEmailUpdateDTO.getMobile());
		if (UserType.CUSTOMER.equals(profile.getUserType())) {
			log.info("updating mobile for Customer in CustomerProfile and UserDetail");
//			getFromCore
			UserDetail userDetail = UserDetail.builder().build();
			userDetail.setMobile(mobileEmailUpdateDTO.getEmail());
//			Call Core to save OrgDetail
		}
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

}
