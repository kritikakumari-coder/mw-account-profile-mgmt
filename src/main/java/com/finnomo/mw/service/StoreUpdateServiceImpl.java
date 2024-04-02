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
import static com.finnomo.mw.repo.CustomerProfileRepository.LATITUDE;
import static com.finnomo.mw.repo.CustomerProfileRepository.LONGITUDE;
import static com.finnomo.mw.repo.CustomerProfileRepository.MOBILE;
import static com.finnomo.mw.repo.CustomerProfileRepository.NATIONALITY;
import static com.finnomo.mw.repo.CustomerProfileRepository.PARENT_CUSTOMER_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.RESIDENT_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.SERVICE_NUMBER;
import static com.finnomo.mw.repo.CustomerProfileRepository.STORE_TYPE;
import static com.finnomo.mw.repo.CustomerProfileRepository.USER_SUB_TYPE;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AlertConfigDTO;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreUpdateDto;
import com.finnomo.mw.dto.StoreUpdateMasterDto;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.OrganizationType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AlertConfigRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.QcbUtility;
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
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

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
	//	validateMobile(request, storeUpdateDto);  MM-10832 : Mobile Validation removed for store
		validateEmail(storeUpdateDto);
		validateOrganization(storeUpdateDto, masterDto);
		validateAddress(masterDto);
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

	private void validateAddress(StoreUpdateMasterDto masterDto) {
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
		CustomerProfile storeProfile = masterDto.getStore();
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
		if (storeUpdateDto.getUserSubType() != null)
			storeUpdateDetails.put(USER_SUB_TYPE, storeUpdateDto.getUserSubType());
		storeUpdateDetails.put(FIRST_NAME,
				StringUtils.defaultIfBlank(storeUpdateDto.getFirstName(), storeProfile.getFirstName()));
		storeUpdateDetails.put(NATIONALITY,
				StringUtils.defaultIfBlank(storeUpdateDto.getNationality(), storeProfile.getCustomerNationality()));
		storeUpdateDetails.put(STORE_TYPE,
				StringUtils.defaultIfBlank(storeUpdateDto.getStoreLevel(), storeProfile.getStoreType()));
		storeUpdateDetails.put(RESIDENT_ID,
				StringUtils.defaultIfBlank(storeUpdateDto.getResidentId(), storeProfile.getResidentId()));
		storeUpdateDetails.put(PARENT_CUSTOMER_ID, StringUtils.defaultIfBlank(storeUpdateDto.getOrganizationCode(),
				String.valueOf(storeProfile.getParentCustomerId())));
		storeUpdateDetails.put(CR_NO, StringUtils.defaultIfBlank(storeUpdateDto.getCommercialRegistrationNumber(),
				storeProfile.getCommercialRegistrationNumber()));
		if (!StringUtils.isEmpty(storeUpdateDto.getMerchantIdentifierParameter())) {
			storeUpdateDetails.put(SERVICE_NUMBER,
					QcbUtility.getServiceNumber(storeUpdateDto.getMerchantIdentifierParameter()));
		}
		storeUpdateDetails.put(LATITUDE,
				StringUtils.defaultIfBlank(storeUpdateDto.getLatitude(), storeProfile.getLatitude()));
		storeUpdateDetails.put(LONGITUDE,
				StringUtils.defaultIfBlank(storeUpdateDto.getLongitude(), storeProfile.getLongitude()));
		storeUpdateDetails.put(CREATED_BY,
				StringUtils.defaultIfBlank(storeUpdateDto.getCreatedAgentId(), storeProfile.getCreatedBy()));
		OrganizationDetails organization = organizationDetailsRepository
				.findByOrgId(masterDto.getOrganization().getCustomerId());

		if (organization.getOrgType() == OrganizationType.LFR_MERCHANT) {
			try {
				CustomerWallet wallet = customerWalletRepository.findByCustomerId(masterDto.getStore().getCustomerId());
				if (wallet != null) {

				    AlertConfigDTO alert = alertConfigRepo.findByWalletId(wallet.getCustomerWalletId());
				    if (alert != null) {
				        if (storeUpdateDto.getIsStoreBalaceAlertEnabled() != null
				                && !(alert.getIsActive() && storeUpdateDto.getIsStoreBalaceAlertEnabled())) {
				            alert.setIsActive(storeUpdateDto.getIsStoreBalaceAlertEnabled());
				        }
				        alert.setMinAmount(storeUpdateDto.getCutoffBalance());
				        alertConfigRepo.saveAndFlush(alert);
				    } else {
				        if (storeUpdateDto.getIsStoreBalaceAlertEnabled() != null
				                && storeUpdateDto.getIsStoreBalaceAlertEnabled().equals(Boolean.TRUE)) {
				        	AlertConfigDTO alertConfig = AlertConfigDTO.builder()
				                    .walletId(wallet.getCustomerWalletId())
				                    .isActive(storeUpdateDto.getIsStoreBalaceAlertEnabled())
				                    .walletType(wallet.getWalletType())
				                    .minAmount(storeUpdateDto.getCutoffBalance())
				                    .alertTo(masterDto.getOrganization().getEmail())
				                    .updatedTimestamp(new Timestamp(System.currentTimeMillis())).build();
				            alertConfigRepo.saveAndFlush(alertConfig);
				        }
				    }
				}
			} catch (Exception e) {
				log.info("exception is : {}", e.getMessage());
			}

		}
	}

	private void updateAddressDetails(StoreUpdateDto storeUpdateDto, Map<String, Object> addressUpdateDetails,
			StoreUpdateMasterDto masterDto) {
		CustomerAddressDTO addressDTO = storeUpdateDto.getAddress();
		if (masterDto.getAddress() != null && addressDTO != null) {
			Address address = masterDto.getAddress();
			addressUpdateDetails.put(CITY, StringUtils.defaultIfBlank(addressDTO.getCustomerCity(), address.getCity()));
			addressUpdateDetails.put(ZONE_NUMBER,
					StringUtils.defaultIfBlank(addressDTO.getZoneNumber(), address.getZoneNumber()));
			addressUpdateDetails.put(UNIT_NUMBER,
					StringUtils.defaultIfBlank(addressDTO.getUnitNumber(), address.getUnitNumber()));
			addressUpdateDetails.put(HOUSE_NO,
					StringUtils.defaultIfBlank(addressDTO.getBuildingNumber(), address.getBuildingNumber()));
			addressUpdateDetails.put(PIN_CODE,
					StringUtils.defaultIfBlank(addressDTO.getCustomerPinCode(), address.getPinCode()));
			addressUpdateDetails.put(STREET_NUMBER,
					StringUtils.defaultIfBlank(addressDTO.getCustomerStreet(), address.getStreetNumber()));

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
			//	producer.sendEmailAndSmsToTopic(queueDTO);

			}
			return responseDTO;
		}
		Address address = masterDto.getAddress();
		if (!addressUpdateDetails.isEmpty() && address != null) {

			responseDTO = webClient.updateCore(CoreAPIConstants.CUSTOMER_ADDRESS + address.getId(),
					addressUpdateDetails);

		}
		if (responseDTO.getStatusCode() > ResponseCodeConstant.SUCCESS_CODE) {
			responseDTO.setMessage("Store updated succesfully");
		}
		userDetailRepository.save(storeAgent);
		queueDTO = QueueDTO.builder().codeConstant(EngagementConstants.SUCCESS_STORE_UPDATION)
				.customerId(masterDto.getStore().getCustomerId()).lang(masterDto.getStore().getAppLanguage())
				.additionalFields(map).build();
	//	producer.sendEmailAndSmsToTopic(queueDTO);
		return responseDtoBuilder.build(responseDTO.getStatusCode(), responseDTO.getMessage());

	}

}
