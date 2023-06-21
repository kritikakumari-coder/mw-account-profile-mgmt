package com.finnomo.mw.service;

import static com.finnomo.mw.repo.AddressRepository.CITY;
import static com.finnomo.mw.repo.AddressRepository.HOUSE_NO;
import static com.finnomo.mw.repo.AddressRepository.PIN_CODE;
import static com.finnomo.mw.repo.AddressRepository.STREET_NUMBER;
import static com.finnomo.mw.repo.AddressRepository.UNIT_NUMBER;
import static com.finnomo.mw.repo.AddressRepository.ZONE_NUMBER;
import static com.finnomo.mw.repo.CustomerProfileRepository.CREATED_BY;
import static com.finnomo.mw.repo.CustomerProfileRepository.CR_NO;
import static com.finnomo.mw.repo.CustomerProfileRepository.EMAIL;
import static com.finnomo.mw.repo.CustomerProfileRepository.FIRST_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.LAST_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.LATITUDE;
import static com.finnomo.mw.repo.CustomerProfileRepository.LONGITUDE;
import static com.finnomo.mw.repo.CustomerProfileRepository.MIDDLE_NAME;
import static com.finnomo.mw.repo.CustomerProfileRepository.MOBILE;
import static com.finnomo.mw.repo.CustomerProfileRepository.NATIONALITY;
import static com.finnomo.mw.repo.CustomerProfileRepository.PARENT_CUSTOMER_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.RESIDENT_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.SERVICE_NUMBER;
import static com.finnomo.mw.repo.CustomerProfileRepository.STORE_TYPE;
import static com.finnomo.mw.repo.CustomerProfileRepository.USER_SUB_TYPE;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreUpdateDto;
import com.finnomo.mw.dto.StoreUpdateMasterDto;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AlertConfigRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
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
	private CustomerWalletRepository customerWalletRepository;
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	private AlertConfigRepository alertConfigRepo;
	@Autowired
	private Producer producer;

	@Override
	public ResponseDTO updateStore(HttpServletRequest request, StoreUpdateDto storeUpdateDto) {
		StoreUpdateMasterDto masterDto = new StoreUpdateMasterDto();
		validateUpdateStoreRequest(request, storeUpdateDto, masterDto);
		log.info("updateStore() validations pass");
		Map<String, Object> storeUpdateDetails = new HashMap<>();
		updateStoreDetails(storeUpdateDto, storeUpdateDetails, masterDto);

		Map<String, Object> addressUpdateDetails = new HashMap<>();
		updateAddressDetails(storeUpdateDto, addressUpdateDetails, masterDto);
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
		CustomerProfile store = customerProfileRepository.findByCustomerIdAndUserType(storeUpdateDto.getStoreId(),
				UserType.STORE);
		if (store == null) {
			log.info("No enabled store found for storeId: {}", storeUpdateDto.getStoreId());
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		storeUpdateDto.setOrganizationCode(String.valueOf(store.getParentCustomerId()));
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

		if (StringUtils.isNotBlank(storeUpdateDto.getOrganizationCode())) {
			CustomerProfile organization = customerProfileRepository
					.findByCustomerId(Long.valueOf(storeUpdateDto.getOrganizationCode()));
			if (organization == null) {
				log.info("No Organization exist for: {}", storeUpdateDto.getOrganizationCode());
				throw new ValidationException(ResponseCodeConstant.INVALID_ORGANIZATION_CODE);
			}
			masterDto.setOrganization(organization);
			log.info("Organization code is : {}", storeUpdateDto.getOrganizationCode());
		}

	}

	private void validateAddress(StoreUpdateDto storeUpdateDto, StoreUpdateMasterDto masterDto) {
		Address storeAddress = addressRepository.findFirstByCustomerId(masterDto.getStore().getCustomerId());
		if (storeAddress == null) {
			log.info("Store address does not exist customerId: {}", masterDto.getStore().getCustomerId());
		}
		masterDto.setAddress(storeAddress);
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
		if (StringUtils.isNotBlank(storeUpdateDto.getMobile())) {
			storeUpdateDetails.put(MOBILE, storeUpdateDto.getMobile());
			masterDto.getUserDetail().setMobile(storeUpdateDto.getMobile());
			if (StringUtils.equals(masterDto.getStore().getMobile(), masterDto.getUserDetail().getUsername()))
				masterDto.getUserDetail().setUsername(storeUpdateDto.getMobile());
		}
		if (StringUtils.isNotBlank(storeUpdateDto.getEmail())) {
			masterDto.getUserDetail().setEmail(storeUpdateDto.getEmail());
			storeUpdateDetails.put(EMAIL, storeUpdateDto.getEmail());
			if (StringUtils.equals(masterDto.getStore().getEmail(), masterDto.getUserDetail().getUsername()))
				masterDto.getUserDetail().setUsername(storeUpdateDto.getEmail());
		}

		if (StringUtils.isNotBlank(storeUpdateDto.getFirstName()))
			storeUpdateDetails.put(FIRST_NAME, storeUpdateDto.getFirstName());
		if (StringUtils.isNotBlank(storeUpdateDto.getLastName()))
			storeUpdateDetails.put(LAST_NAME, storeUpdateDto.getLastName());
		if (StringUtils.isNotBlank(storeUpdateDto.getMiddleName()))
			storeUpdateDetails.put(MIDDLE_NAME, storeUpdateDto.getMiddleName());
		if (StringUtils.isNotBlank(storeUpdateDto.getNationality()))
			storeUpdateDetails.put(NATIONALITY, storeUpdateDto.getNationality());
		if (StringUtils.isNotBlank(storeUpdateDto.getStoreLevel()))
			storeUpdateDetails.put(STORE_TYPE, storeUpdateDto.getStoreLevel());
		if (storeUpdateDto.getUserSubType() != null)
			storeUpdateDetails.put(USER_SUB_TYPE, storeUpdateDto.getUserSubType());
		if (StringUtils.isNotBlank(storeUpdateDto.getResidentId()))
			storeUpdateDetails.put(RESIDENT_ID, storeUpdateDto.getResidentId());
		if (StringUtils.isNotBlank(storeUpdateDto.getOrganizationCode()))
			storeUpdateDetails.put(PARENT_CUSTOMER_ID, storeUpdateDto.getOrganizationCode());
		if (StringUtils.isNotBlank(storeUpdateDto.getCommercialRegistrationNumber()))
			storeUpdateDetails.put(CR_NO, storeUpdateDto.getCommercialRegistrationNumber());
		if (StringUtils.isNotBlank(storeUpdateDto.getMerchantIdentifierParameter()))
			storeUpdateDetails.put(SERVICE_NUMBER, storeUpdateDto.getMerchantIdentifierParameter());
		if (StringUtils.isNotBlank(storeUpdateDto.getLatitude()))
			storeUpdateDetails.put(LATITUDE, storeUpdateDto.getLatitude());
		if (StringUtils.isNotBlank(storeUpdateDto.getLongitude()))
			storeUpdateDetails.put(LONGITUDE, storeUpdateDto.getLongitude());
		if (StringUtils.isNotBlank(storeUpdateDto.getCreatedAgentId()))
			storeUpdateDetails.put(CREATED_BY, storeUpdateDto.getCreatedAgentId());
		if (masterDto.getOrganization().getUserSubType() == UserSubType.LFR_MERCHANT) {
			Optional.ofNullable(customerWalletRepository.findByCustomerId(masterDto.getStore().getCustomerId()))
					.ifPresent(
							wallet -> Optional.ofNullable(alertConfigRepo.findByWalletId(wallet.getCustomerWalletId()))
									.ifPresent(alert -> {
										if (storeUpdateDto.getIsStoreBalaceAlertEnabled() != null
												&& !(alert.getIsActive()
														&& storeUpdateDto.getIsStoreBalaceAlertEnabled()))
											alert.setIsActive(storeUpdateDto.getIsStoreBalaceAlertEnabled());
										alert.setMinAmount(storeUpdateDto.getCutoffBalance());
										alertConfigRepo.saveAndFlush(alert);
									}));

		}
	}

	private void updateAddressDetails(StoreUpdateDto storeUpdateDto, Map<String, Object> addressUpdateDetails,
			StoreUpdateMasterDto masterDto) {
		CustomerAddressDTO addressDTO = storeUpdateDto.getAddress();
		if (masterDto.getAddress() != null && addressDTO != null) {
			if (StringUtils.isNotBlank(addressDTO.getCustomerCity()))
				addressUpdateDetails.put(CITY, addressDTO.getCustomerCity());
			if (StringUtils.isNotBlank(addressDTO.getZoneNumber()))
				addressUpdateDetails.put(ZONE_NUMBER, addressDTO.getZoneNumber());
			if (StringUtils.isNotBlank(addressDTO.getUnitNumber()))
				addressUpdateDetails.put(UNIT_NUMBER, addressDTO.getUnitNumber());
			if (StringUtils.isNotBlank(addressDTO.getCustomerBuildingName()))
				addressUpdateDetails.put(HOUSE_NO, addressDTO.getCustomerBuildingName());
			if (StringUtils.isNotBlank(addressDTO.getBuildingNumber()))
				addressUpdateDetails.put(HOUSE_NO, addressDTO.getBuildingNumber());
			if (StringUtils.isNotBlank(addressDTO.getCustomerPinCode()))
				addressUpdateDetails.put(PIN_CODE, addressDTO.getCustomerPinCode());
			if (StringUtils.isNotBlank(addressDTO.getCustomerStreet()))
				addressUpdateDetails.put(STREET_NUMBER, addressDTO.getCustomerStreet());
		} else if (masterDto.getAddress() == null) {
			if (addressDTO == null) {
				addressDTO = CustomerAddressDTO.builder().customerCity(storeUpdateDto.getLocation())
						.customerAddressType(AddressTypeEnum.PRIMARY).build();
			}

			Address newAddress = Address.builder().customerId(storeUpdateDto.getStoreId())
					.pinCode(addressDTO.getCustomerPinCode()).city(addressDTO.getCustomerCity())
					.houseNo(addressDTO.getCustomerBuildingName()).zoneNumber(addressDTO.getZoneNumber())
					.streetNumber(addressDTO.getCustomerStreet()).unitNumber(addressDTO.getUnitNumber())
					.country(addressDTO.getCountry()).addressType(AddressTypeEnum.PRIMARY)
					.userType(AddressUserType.STORE).build();
			addressRepository.save(newAddress);

		}

	}

	@Transactional
	private ResponseDTO updateDetailsInDB(StoreUpdateMasterDto masterDto, Map<String, Object> storeUpdateDetails,
			Map<String, Object> addressUpdateDetails) {
		ResponseDTO responseDTO = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		CustomerProfile store = masterDto.getStore();
		UserDetail storeAgent = masterDto.getUserDetail();
		QueueDTO queueDTO = null;
		Map<String, Object> map = new HashMap<>();
		map.put(ApplicationConstants.ORGANIZATION_NAME, masterDto.getOrganization().getFullName());
		map.put(EngagementConstants.OLD_MOBILE, masterDto.getStore().getMobile());
		map.put(EngagementConstants.STORE_NAME, masterDto.getStore().getFullName());

		if (!storeUpdateDetails.isEmpty())
			responseDTO = webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + store.getCustomerProfileId(),
					storeUpdateDetails);

		if (responseDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("store Update failed for customerId: {}", store.getCustomerId());
			if (storeUpdateDetails.containsKey(ApplicationConstants.MOBILE)) {
				map.put(ApplicationConstants.MOBILE, storeUpdateDetails.get(ApplicationConstants.MOBILE));

				queueDTO = QueueDTO.builder().codeConstant(EngagementConstants.REJECTED_STORE_UPDATION)
						.customerId(masterDto.getStore().getCustomerId()).lang(masterDto.getStore().getAppLanguage())
						.additionalFields(map).build();
				producer.sendEmailAndSmsToTopic(queueDTO);

			}
			return responseDTO;
		}
		Address address = masterDto.getAddress();
		if (!addressUpdateDetails.isEmpty() && address != null) {

			responseDTO = webClient.updateCore(CoreAPIConstants.CUSTOMER_ADDRESS + address.getId(),
					addressUpdateDetails);

		}

		userDetailRepository.save(storeAgent);
		queueDTO = QueueDTO.builder().codeConstant(EngagementConstants.SUCCESS_STORE_UPDATION)
				.customerId(masterDto.getStore().getCustomerId()).lang(masterDto.getStore().getAppLanguage())
				.additionalFields(map).build();
		producer.sendEmailAndSmsToTopic(queueDTO);
		return responseDtoBuilder.build(responseDTO.getStatusCode(), responseDTO.getMessage());

	}

}
