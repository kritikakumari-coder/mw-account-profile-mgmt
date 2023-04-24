package com.finnomo.mw.service;

import static com.finnomo.mw.repo.CustomerProfileRepository.ACCOUNT_TYPE;
import static com.finnomo.mw.repo.CustomerProfileRepository.APP_LANGUAGE;
import static com.finnomo.mw.repo.CustomerProfileRepository.IS_NOTIFICATION_ENABLED;
import static com.finnomo.mw.repo.CustomerProfileRepository.IS_TXN_EMAIL_NOTIFICATION_ENABLED;
import static com.finnomo.mw.repo.CustomerProfileRepository.SOURCE_OF_FUNDS;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.EnableDisableBioDTO;
import com.finnomo.mw.dto.ProfileUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class ProfileUpdateService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Autowired
	private WebClientUtility webClient;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;
	
	@Autowired
	private WebClientUtility webClientUtility;


	public ResponseDTO update(HttpServletRequest request, ProfileUpdateDTO profileUpdateDTO) {
		if (profileUpdateDTO == null) {
			log.info("update() fails, Invalid Request, language is null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		Long customerId = profileUpdateDTO.getCustomerId();
		if (Channel.APP.equals(Utility.getChannel(request)))
			customerId = Utility.getCustomerId(request);

		CustomerProfile profile = validateProfile(customerId);

		ResponseDTO responseDto = updateProfile(profileUpdateDTO, profile);
		if (responseDto.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("Customer Profile Update Fails");
			return responseDto;
		}

		responseDto = updateAddress(profileUpdateDTO.getAddress());
		if (responseDto.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("Address Update Fails");
			return responseDto;
		}

		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private ResponseDTO updateProfile(ProfileUpdateDTO profileUpdateDTO, CustomerProfile profile) {
		Map<String, Object> map = new HashMap<>();
		if (profileUpdateDTO.getLanguage() != null)
			map.put(APP_LANGUAGE, profileUpdateDTO.getLanguage());
		if (profileUpdateDTO.getIsNotificationEnabled() != null)
			map.put(IS_NOTIFICATION_ENABLED, profileUpdateDTO.getIsNotificationEnabled());
		if (profileUpdateDTO.getSourceOfFunds() != null)
			map.put(SOURCE_OF_FUNDS, profileUpdateDTO.getSourceOfFunds());
		if (profileUpdateDTO.getIsTxnEmailNotificationEnabled() != null) {
			map.put(IS_TXN_EMAIL_NOTIFICATION_ENABLED, profileUpdateDTO.getIsTxnEmailNotificationEnabled());
		}
		if (profileUpdateDTO.getAccountType() != null) {
			map.put(ACCOUNT_TYPE, profileUpdateDTO.getAccountType());
		}

		if (map.isEmpty()) {
			log.info("No Profile Update");
			return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + profile.getCustomerProfileId(), map);

	}

	private ResponseDTO updateAddress(Map<String, Object> address) {
		String addressId = "id";
		if (address == null || address.get(addressId) == null) {
			log.info("No Address update");
			return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		Long id = null;
		try {
			id = Long.valueOf(String.valueOf(address.get(addressId)));
		} catch (Exception e) {
			log.info("updateAddress() fails, Invalid Id: {}", address.get(addressId));
		}

		if (id == null || id == 0) {
			log.info("updateAddress() fails, Invalid Id: {}", address.get(addressId));
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return webClient.updateCore(CoreAPIConstants.CUSTOMER_ADDRESS + id, address);
	}

	private CustomerProfile validateProfile(Long customerId) {
		if (customerId == null || customerId == 0) {
			log.info("validateProfile() fails, customerId is null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId); // Get from CORE
		if (profile == null) {
			log.info("validateProfile() fails, No profile for customerId: {}", customerId);
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		return profile;
	}

	public ResponseEntity<Object> enableDisableBioDetails(HttpServletRequest request, @Valid EnableDisableBioDTO bio) {

		ResponseDTO data = null;
		try {
			String headerCustomerId = request.getAttribute(ApplicationConstants.CUSTOMER_ID).toString();
			Long customerId = Long.valueOf(headerCustomerId);
			boolean status = true;
			UserDetail userDetail = userDetailRepository.findFirstByCustomerId(customerId);
			if (userDetail == null) {
				log.info(LoggerConstants.USER_DETAILS_DOES_NOT_EXIST, customerId);
				return new ResponseEntity<>(responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE),
						HttpStatus.OK);
			}
			CustomerAuth customerAuthInstance = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			if (customerAuthInstance == null) {
				log.info("Customer Id {} , Customer auth details does not exist", customerId);
				return new ResponseEntity<>(responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE),
						HttpStatus.OK);
			}
			Map<String, Object> authMap = new HashMap<>();
			if (bio.getAction().equalsIgnoreCase(ApplicationConstants.BIO_ENABLE))
				authMap.put(ApplicationConstants.IS_BIOMETRIC_ENABLED, true);
			else if (bio.getAction().equalsIgnoreCase(ApplicationConstants.BIO_DISABLE))
				authMap.put(ApplicationConstants.IS_BIOMETRIC_ENABLED, false);
			else
				status = false;

			if (status) {
				customerAuthRepository.update(authMap, customerAuthInstance);

//				revokeToken(request);
				webClientUtility.revokeToken();
				if (bio.getAction().equalsIgnoreCase(ApplicationConstants.BIO_ENABLE))
					data = responseDtoBuilder.build(ResponseCodeConstant.BIOMETRIC_SUCCESS_CODE);
				else if (bio.getAction().equalsIgnoreCase(ApplicationConstants.BIO_DISABLE))
					data = responseDtoBuilder.build(ResponseCodeConstant.BIOMETRIC_DISABLE_SUCCESS_CODE);
			} else {
				data = responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}
			return new ResponseEntity<>(data, HttpStatus.OK);

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " verification of passcode encountered errors : {}",
					APIConstants.ENABLE_DISABLE_BIO_DETAILS, null, null, e.getMessage());
			data = responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
			return new ResponseEntity<>(data, HttpStatus.OK);
		}
	}

	

}
