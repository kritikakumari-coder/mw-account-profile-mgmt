package com.finnomo.mw.service;

import static com.finnomo.mw.repo.AddressRepository.CITY;
import static com.finnomo.mw.repo.AddressRepository.HOUSE_NO;
import static com.finnomo.mw.repo.AddressRepository.PIN_CODE;
import static com.finnomo.mw.repo.AddressRepository.STREET_NUMBER;
import static com.finnomo.mw.repo.AddressRepository.UNIT_NUMBER;
import static com.finnomo.mw.repo.AddressRepository.ZONE_NUMBER;
import static com.finnomo.mw.repo.CustomerProfileRepository.EMAIL;
import static com.finnomo.mw.repo.CustomerProfileRepository.FIRST_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.KIN_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.LAST_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.MIDDLE_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.MOBILE;
import static com.finnomo.mw.repo.CustomerProfileRepository.NATIONALITY;
import static com.finnomo.mw.repo.CustomerProfileRepository.PARENT_CUSTOMER_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.RESIDENT_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.USER_SUB_TYPE;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreUpdateDto;
import com.finnomo.mw.dto.StoreUpdateMasterDto;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class StoreUpdateServiceImpl implements StoreUpdateService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private AddressRepository addressRepository;
	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;
	@Autowired
	private WebClientUtility webClient;

	@Override
	public ResponseDTO updateStore(HttpServletRequest request, StoreUpdateDto storeUpdateDto) {
		StoreUpdateMasterDto masterDto = new StoreUpdateMasterDto();
		validateUpdateStoreRequest(request, storeUpdateDto, masterDto);
		log.info("updateStore() validations pass");
		Map<String, Object> storeUpdateDetails = new HashMap<>();
		updateStoreDetails(storeUpdateDto, storeUpdateDetails, masterDto);

		Map<String, Object> addressUpdateDetails = new HashMap<>();
		updateAddressDetails(storeUpdateDto, addressUpdateDetails);

//		QCB

		return updateDetailsInDB(masterDto, storeUpdateDetails, addressUpdateDetails);
	}

	private void validateUpdateStoreRequest(HttpServletRequest request, StoreUpdateDto storeUpdateDto,
			StoreUpdateMasterDto masterDto) {
		validateChannel(request);
		validateStore(storeUpdateDto, masterDto);
		validateMobile(request, storeUpdateDto);
		validateEmail(storeUpdateDto);
		validateOrganization(storeUpdateDto, masterDto);
		validateAddress(storeUpdateDto, masterDto);
		validateUserDetail(masterDto);
		validateCustomerAuth(masterDto);
	}

	private void validateChannel(HttpServletRequest request) {
		Channel channel = Utility.getChannel(request);
		if (!Channel.WEB.equals(channel)) {
			log.info("only web Channel is allowed, but channel is: {}", channel);
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

	private void validateStore(StoreUpdateDto storeUpdateDto, StoreUpdateMasterDto masterDto) {
		CustomerProfile store = customerProfileRepository.findFirstByReferenceIdAndUserType(storeUpdateDto.getStoreId(),
				UserType.STORE);
		if (store == null) {
			log.info("No enabled store found for storeId: {}", storeUpdateDto.getStoreId());
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		masterDto.setStore(store);
	}

	private void validateMobile(HttpServletRequest request, StoreUpdateDto storeUpdateDto) {
		String mobile = storeUpdateDto.getMobile();
		if (StringUtils.isBlank(mobile))
			return;
		if (!ValidatorUtility.isValidMsisdn(mobile)) {
			log.info("invalid mobile: {}", mobile);
			throw new ValidationException(ResponseCodeConstant.INVALID_MSISDN_CODE);
		}
		UserType userType = Utility.getUserType(request);
		UserSubType userSubType = Utility.getUserSubType(request);
		CustomerProfile customerProfile = customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType(mobile,
				userType, userSubType);
		if (customerProfile != null) {
			log.info("user already exist for mobile: {}, userType: {}, userSubType: {}", mobile, userType, userSubType);
			throw new ValidationException(ResponseCodeConstant.USER_ALREDY_EXISTS_CODE);
		}
	}

	private void validateEmail(StoreUpdateDto storeUpdateDto) {
		String email = storeUpdateDto.getEmail();
		if (StringUtils.isNotBlank(email) && !ValidatorUtility.isValidEmail(email)) {
			log.info("invalid Email: {}", email);
			throw new ValidationException(ResponseCodeConstant.INVALID_EMAIL_CODE);
		}
	}

	private void validateOrganization(StoreUpdateDto storeUpdateDto, StoreUpdateMasterDto masterDto) {

		if (StringUtils.isBlank(storeUpdateDto.getOrganizationCode())) {
			log.info("Invalid Organization code is null: {}", storeUpdateDto.getOrganizationCode());
			throw new ValidationException(ResponseCodeConstant.INVALID_ORGANIZATION_CODE);
		}

		CustomerProfile organization = customerProfileRepository
				.findFirstByReferenceId(storeUpdateDto.getOrganizationCode());
		if (organization == null) {
			log.info("No Organization exist for: {}", storeUpdateDto.getOrganizationCode());
			throw new ValidationException(ResponseCodeConstant.INVALID_ORGANIZATION_CODE);
		}
		masterDto.setOrganization(organization);
	}

	private void validateAddress(StoreUpdateDto storeUpdateDto, StoreUpdateMasterDto masterDto) {
		AddressDTO address = storeUpdateDto.getAddress();
		if (!isAddressFieldValid(address.getZoneNumber()) || !isAddressFieldValid(address.getUnitNumber())
				|| !isAddressFieldValid(address.getPinCode()) || !isAddressFieldValid(address.getStreetNumber())
				|| !isAddressFieldValid(address.getHouseNo())) {
			log.info("invalid Address fields");
			throw new ValidationException(ResponseCodeConstant.INVALID_ADDRESS_CODE);
		}

		Address storeAddress = addressRepository.findFirstByCustomerId(masterDto.getStore().getCustomerId());
		if (storeAddress == null) {
			log.info("Store address does not exist customerId: {}", masterDto.getStore().getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		masterDto.setAddress(storeAddress);
	}

	private boolean isAddressFieldValid(String addressField) {
		return !(StringUtils.isNotBlank(addressField) && (addressField.length() < 1 || addressField.length() > 50));
	}

	private void validateUserDetail(StoreUpdateMasterDto masterDto) {
		UserDetail userDetail = userDetailRepository.findFirstByCustomerId(masterDto.getStore().getCustomerId());
		if (userDetail == null) {
			log.info("Store user details does not exist for customerId: {}", masterDto.getStore().getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		masterDto.setUserDetail(userDetail);
	}

	private void validateCustomerAuth(StoreUpdateMasterDto masterDto) {
		CustomerAuth customerAuth = customerAuthRepository
				.findByUserDetailId(masterDto.getUserDetail().getUserDetailId());
		if (customerAuth == null) {
			log.info("Store auth details does not exist userDetailId: {}", masterDto.getUserDetail().getUserDetailId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		masterDto.setCustomerAuth(customerAuth);
	}

	private void updateStoreDetails(StoreUpdateDto storeUpdateDto, Map<String, Object> storeUpdateDetails,
			StoreUpdateMasterDto masterDto) {
		if (StringUtils.isNotBlank(storeUpdateDto.getMobile()))
			storeUpdateDetails.put(MOBILE, storeUpdateDto.getMobile());
		if (StringUtils.isNotBlank(storeUpdateDto.getEmail()))
			storeUpdateDetails.put(EMAIL, storeUpdateDto.getEmail());
		if (StringUtils.isNotBlank(storeUpdateDto.getFirstName()))
			storeUpdateDetails.put(FIRST_NAME, storeUpdateDto.getFirstName());
		if (StringUtils.isNotBlank(storeUpdateDto.getLastName()))
			storeUpdateDetails.put(LAST_NAME, storeUpdateDto.getLastName());
		if (StringUtils.isNotBlank(storeUpdateDto.getMiddleName()))
			storeUpdateDetails.put(MIDDLE_NAME, storeUpdateDto.getMiddleName());
		if (StringUtils.isNotBlank(storeUpdateDto.getNationality()))
			storeUpdateDetails.put(NATIONALITY, storeUpdateDto.getNationality());
		if (StringUtils.isNotBlank(storeUpdateDto.getStoreLevel()))
			storeUpdateDetails.put(KIN_ID, storeUpdateDto.getStoreLevel());
		if (storeUpdateDto.getUserSubType() != null)
			storeUpdateDetails.put(USER_SUB_TYPE, storeUpdateDto.getUserSubType());
		if (StringUtils.isNotBlank(storeUpdateDto.getResidentId()))
			storeUpdateDetails.put(RESIDENT_ID, storeUpdateDto.getResidentId());
		if (StringUtils.isNotBlank(storeUpdateDto.getOrganizationCode()))
			storeUpdateDetails.put(PARENT_CUSTOMER_ID, masterDto.getOrganization().getCustomerId());
	}

	private void updateAddressDetails(StoreUpdateDto storeUpdateDto, Map<String, Object> addressUpdateDetails) {
		AddressDTO addressDTO = storeUpdateDto.getAddress();
		if (StringUtils.isNotBlank(addressDTO.getCity()))
			addressUpdateDetails.put(CITY, addressDTO.getCity());
		if (StringUtils.isNotBlank(addressDTO.getZoneNumber()))
			addressUpdateDetails.put(ZONE_NUMBER, addressDTO.getZoneNumber());
		if (StringUtils.isNotBlank(addressDTO.getUnitNumber()))
			addressUpdateDetails.put(UNIT_NUMBER, addressDTO.getUnitNumber());
		if (StringUtils.isNotBlank(addressDTO.getHouseNo()))
			addressUpdateDetails.put(HOUSE_NO, addressDTO.getHouseNo());
		if (StringUtils.isNotBlank(addressDTO.getPinCode()))
			addressUpdateDetails.put(PIN_CODE, addressDTO.getPinCode());
		if (StringUtils.isNotBlank(addressDTO.getStreetNumber()))
			addressUpdateDetails.put(STREET_NUMBER, addressDTO.getStreetNumber());
	}

	@Transactional
	private ResponseDTO updateDetailsInDB(StoreUpdateMasterDto masterDto, Map<String, Object> storeUpdateDetails,
			Map<String, Object> addressUpdateDetails) {
		ResponseDTO responseDTO = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		CustomerProfile store = masterDto.getStore();
		if (!storeUpdateDetails.isEmpty())
			responseDTO = webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + store.getCustomerProfileId(),
					storeUpdateDetails);

		if (responseDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("store Update failed for customerId: {}", store.getCustomerId());
			return responseDTO;
		}

		Address address = masterDto.getAddress();
		responseDTO = webClient.updateCore(CoreAPIConstants.CUSTOMER_ADDRESS + address.getId(), addressUpdateDetails);
		return responseDTO;

	}

}
