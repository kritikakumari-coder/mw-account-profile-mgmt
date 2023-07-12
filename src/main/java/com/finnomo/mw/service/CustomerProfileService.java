package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CustomerProfileService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	public ResponseDTO findFirstProfileByCustomerId(Long requestId, Long customerId) {

		log.info("RequestId:{} , findFirstProfileByCustomerId :{} ", requestId, customerId);

		CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId);
		log.info(ApplicationConstants.REQUESTID_CUSTOMER_PROFILE_LOG_PREFIX, requestId, profile);

		return validateProfile(profile);
	}

	public ResponseDTO findFirstProfileByMobile(Long requestId, String mobile) {

		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		UserType userType = Utility.getUserType(request);
		UserSubType userSubType = Utility.getUserSubType(request);

		log.info("RequestId:{} , findFirstProfileByMobile :{} ", requestId, mobile);

		CustomerProfile profile = customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType(mobile, userType,
				userSubType);
		log.info(ApplicationConstants.REQUESTID_CUSTOMER_PROFILE_LOG_PREFIX, requestId, profile);

		return validateProfile(profile);
	}

	private ResponseDTO validateProfile(CustomerProfile profile) {
		if (profile != null && profile.getMobile().startsWith("D"))
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, profile);
		else
			return responseDTOBuilder.build(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);
	}

}
