package com.finnomo.mw.service;

import static com.finnomo.mw.repo.CustomerProfileRepository.EMAIL;
import static com.finnomo.mw.repo.CustomerProfileRepository.EMAIL_VERIFICATION_DATE;
import static com.finnomo.mw.repo.CustomerProfileRepository.IS_EMAIL_VERIFIED;
import static com.finnomo.mw.repo.EmailVerifyRequestRepository.LINK_EXPIRED;
import static com.finnomo.mw.repo.EmailVerifyRequestRepository.LINK_EXPIRED_TIME;

import java.sql.Timestamp;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.EmailVerifyRequestDTO;
import com.finnomo.mw.dto.EnableDisableBioDTO;
import com.finnomo.mw.dto.MaintenanceDto;
import com.finnomo.mw.dto.MaintenanceResponseDto;
import com.finnomo.mw.dto.OauthAccessToken;
import com.finnomo.mw.dto.ProfileUpdateDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.Language;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.exception.WebClientException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields.RFIField;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletMaintenanceRepository;
import com.finnomo.mw.repo.DefaultAccessRightsRepository;
import com.finnomo.mw.repo.EmailVerifyRequestRepository;
import com.finnomo.mw.repo.OauthAccessTokenRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.NonNullBeanUtil;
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
public class ProfileUpdateService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private EmailVerifyRequestRepository emailVerifyRequestRepository;

	@Autowired
	private WebClientUtility webClient;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;

	@Autowired
	private EngagementMasterService engagementMasterService;
	@Autowired
	private NotificationQueueService notificationService;

	@Autowired
	private AddressRepository addressRepository;

    @Autowired
    private CustomerWalletMaintenanceRepository customerWalletMaintenanceRepository;

    @Autowired
    AgentDetailRepository agentDetailRepository;

    @Autowired
    DefaultAccessRightsRepository defaultAccessRightsRepository;

	@Autowired
	private RfiService rfiService;
	@Autowired
	private Producer producer;
	
	@Autowired
	private OauthAccessTokenRepository oauthAccessTokenRepository;

	@Autowired
	private Utility utility;

	@Value("${security.signing-key}")
	private String secret;
	@Value("${email.token.validity}")
	private Integer emailTokenValidity;
	@Value("${max.email.verify.count}")
	private Integer verifyMaxEmailCount;
	@Value("${brand.name}")
	private String brandName;
	@Value("${email.verificaton.url}")
	private String emailVerificationUrl;
	@Value("${iPay.img.url}")
	private String iPayImgUrl;
	@Value("${call.center.help.details}")
	private String customerCareHelp;

	public ResponseDTO update(HttpServletRequest request, ProfileUpdateDTO profileUpdateDTO) {
        log.info("Initialize customer update profile ProfileUpdateService.update() channel {}",Utility.getChannel(request));
		if (profileUpdateDTO == null) {
			log.info("update() fails, Invalid Request, language is null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		Long customerId = profileUpdateDTO.getCustomerId();
		if (Channel.APP.equals(Utility.getChannel(request))
				&& !StringUtils.isEmpty(request.getHeader(ApplicationConstants.CUSTOMER_ID)))
			customerId = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
		
		if(profileUpdateDTO.getMobile()!=null && checkIfMobileAlreadyRegisteredWithOtherOrg(profileUpdateDTO.getMobile()))
			return responseDtoBuilder.build(ResponseCodeConstant.MOBILE_NUMBER_ALREADY_REGISTERED);
		
		CustomerProfile profile = validateProfile(customerId);
        ResponseDTO responseDto;
        // set default wallet request from BO Web portal
        log.info("Agent detail email= {}, access role = {}, check default = {}",
                 profileUpdateDTO.getEmail(), profileUpdateDTO.getAccessRoleName(),
                 profileUpdateDTO.getDefaultWallet());
        if (Channel.WEB.equals(Utility.getChannel(request))) {
            log.info("inside the channel");
            MaintenanceResponseDto maintenanceDto = findCustomerAssociateByFcCustomerId(profile.getCustomerId(), request);
                log.info("MaintenanceDto {}",maintenanceDto);
                log.info("maintenanceDto.getAccountAlias() {}",maintenanceDto.getQmpAlias());
                log.info("profileUpdateDTO.getAccountAlias() {}",profileUpdateDTO.getAccountAlias());
                log.info("Objects.isNull(maintenanceDto.getQmpAlias()) {}",Objects.isNull(maintenanceDto.getQmpAlias()));
                log.info("!Objects.isNull(profileUpdateDTO.getAccountAlias()) is not null = {}",!Objects.isNull(profileUpdateDTO.getAccountAlias()));
            if ((Objects.isNull(maintenanceDto.getQmpAlias()) && !Objects.isNull(profileUpdateDTO.getAccountAlias())) ||(maintenanceDto.getIsDefault() != profileUpdateDTO.getDefaultWallet()) ||!maintenanceDto.getQmpAlias()
                                                                                                                                                                       .equalsIgnoreCase(profileUpdateDTO.getAccountAlias())) {
                    log.info("updating the alias to QCB");
                    MaintenanceResponseDto maintenanceResponseDto = updateCustomerDefaultAccount(profileUpdateDTO,
                                                               profile.getCustomerId(), request);
                    log.info("before set default account Fails {}",maintenanceResponseDto);
                    if ("RJCT".equalsIgnoreCase(maintenanceResponseDto.getResponseStatus())) {
                        log.info("set default account Fails");
                        return responseDtoBuilder.build(ResponseCodeConstant.FAILURE_CODE,maintenanceResponseDto.getOriginalMessageNarration());
                    }
                }
        }

		Map<String, Object> map = new HashMap<>();
		map.put(EngagementConstants.OLD_MOBILE, profile.getMobile());
		map.put(EngagementConstants.DATE_TIME, DateUtility.notificationDateTime());
		map.put(EngagementConstants.CC_DETAILS, customerCareHelp);
		//ResponseDTO responseDto = updateProfile(profileUpdateDTO, profile);
        responseDto = updateProfile(profileUpdateDTO, profile);
		if (responseDto.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("Customer Profile Update Fails");
			return responseDto;
		}



		if (profileUpdateDTO.getMobile() != null) {
			QueueDTO queueDTO = QueueDTO.builder().codeConstant(EngagementConstants.SUCCESS_ORGANIZATION_MOBILE_UPDATE)
					.customerId(customerId).additionalFields(map).build();
			producer.sendEmailAndSmsToTopic(queueDTO);
		}

		responseDto = updateAddress(profileUpdateDTO.getCustomerAddress(), profile.getCustomerId(), request);
		if (responseDto.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("Address Update Fails");
			return responseDto;
		}

		if (Boolean.TRUE.equals(profileUpdateDTO.getIsRfiUpdate())) {
			log.info("updating RFI for: {}", customerId);
			responseDto = updateRfiDetails(request, profileUpdateDTO, customerId);
			if (responseDto.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
				log.info("rfi Update Fails, for: {}", customerId);
				return responseDto;
			}
		}

		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private ResponseDTO updateRfiDetails(HttpServletRequest request, ProfileUpdateDTO profileUpdateDTO,
			Long customerId) {
		EnumMap<RFIField, String> map = new EnumMap<>(RFIField.class);
		if (profileUpdateDTO.getProfession() != null)
			map.put(RFIField.RFI_PROFESSION, profileUpdateDTO.getProfession());
		if (profileUpdateDTO.getPlaceOfBirth() != null)
			map.put(RFIField.RFI_PLACEOFBIRTH, profileUpdateDTO.getPlaceOfBirth());
		if (profileUpdateDTO.getCountryOfResidence() != null)
			map.put(RFIField.RFI_ADDR_COUNTRY, profileUpdateDTO.getCountryOfResidence());
		if (profileUpdateDTO.getCountryOfStudy() != null)
			map.put(RFIField.RFI_COUNTRYOFSTUDY, profileUpdateDTO.getCountryOfStudy());
		if (profileUpdateDTO.getSourceOfFunds() != null)
			map.put(RFIField.RFI_SOURCEOFFUND, profileUpdateDTO.getSourceOfFunds());
		if (profileUpdateDTO.getAdditionalName() != null)
			map.put(RFIField.RFI_ADDITIONALNAMES, profileUpdateDTO.getAdditionalName());

		if (profileUpdateDTO.getCustomerAddress() != null) {
			for (CustomerAddressDTO address : profileUpdateDTO.getCustomerAddress()) {
				if (address.getCustomerAddressType().equals(AddressTypeEnum.SECONDARY)) {
					if (address.getZoneNumber() != null)
						map.put(RFIField.RFI_ADDR_ZONENUMBER, address.getZoneNumber());
					if (address.getCustomerBuildingName() != null)
						map.put(RFIField.RFI_ADDR_BUILDINGNUMBER, address.getCustomerBuildingName());
					if (address.getCustomerStreet() != null)
						map.put(RFIField.RFI_ADDR_STREETNUMBER, address.getCustomerStreet());
					if (address.getUnitNumber() != null)
						map.put(RFIField.RFI_ADDR_UNITNUMBER, address.getUnitNumber());
				}
			}
		}

		return rfiService.updateRfi(request, customerId, map, ActionType.CUSTOMERONBOARD);
	}

	private ResponseDTO updateProfile(ProfileUpdateDTO profileUpdateDTO, CustomerProfile profile) {

		Map<String, Object> map = NonNullBeanUtil.describe(profileUpdateDTO);
		if (map.containsKey("customerAddress"))
			map.remove("customerAddress");
		if (map.containsKey("isRfiUpdate"))
			map.remove("isRfiUpdate");
        if(map.containsKey("defaultWallet"))
            map.remove("defaultWallet");
        if(map.containsKey("accountAlias"))
            map.remove("accountAlias");
        if(map.containsKey("email"))
            map.remove("email");
        if(map.containsKey("accessRoleName"))
            map.remove("accessRoleName");

		if (map.isEmpty()) {
			log.info("No Profile Update");
			return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + profile.getCustomerProfileId(), map);

	}

	private ResponseDTO updateAddress(List<CustomerAddressDTO> addresses, Long customerId, HttpServletRequest request) {

		UserType userType = Utility.getUserType(request);
		try {
			if (CollectionUtils.isEmpty(addresses))
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);

			for (CustomerAddressDTO address : addresses) {
				AddressDTO customerAddress = addressRepository.findFirstByCustomerIdAndAddressType(customerId,
						address.getCustomerAddressType());
				if (customerAddress != null) {
					Map<String, Object> addressMap = new HashMap<>();
					setAddressfields(addressMap, address);
					addressRepository.update(addressMap, customerAddress.getId());

				} else {
					Address newAddress = Address.builder().customerId(customerId).pinCode(address.getCustomerPinCode())
							.city(address.getCustomerCity()).houseNo(address.getCustomerBuildingName())
							.zoneNumber(address.getZoneNumber()).streetNumber(address.getCustomerStreet())
							.unitNumber(address.getUnitNumber()).country(address.getCountry())
							.addressType(address.getCustomerAddressType())
							.userType(AddressUserType.valueOf(userType.name())).build();
					addressRepository.save(newAddress);

				}

			}

		} catch (Exception e) {
			log.info("updateAddress() fails, reason: {}", e.getLocalizedMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);

	}

    private MaintenanceResponseDto updateCustomerDefaultAccount(ProfileUpdateDTO profileUpdateDTO, Long customerId, HttpServletRequest request) {
        try {
            log.info("updateCustomerDefaultAccount profileUpdateDTO {} customerId {} ",profileUpdateDTO,customerId);
            MaintenanceDto dto = MaintenanceDto.builder()
                                               .customerId(customerId)
                                               .defaultWallet(profileUpdateDTO.getDefaultWallet())
                                               .accountAlias(profileUpdateDTO.getAccountAlias())
                                               .build();
            log.info("Created MaintenanceDto {}",dto);
               ResponseDTO responseDTO = customerWalletMaintenanceRepository.save(request, dto);
            return webClient.getFirstInstance(responseDTO, MaintenanceResponseDto.class);
        } catch (Exception e) {
            log.info("updateCustomerDefaultAccount() fails, reason: {}", e.getLocalizedMessage());
            throw new WebClientException(e.getMessage());
        }
    }

    private MaintenanceResponseDto findCustomerAssociateByFcCustomerId(Long customerId, HttpServletRequest request) {
        try {
            log.info("findCustomerAssociateByFcCustomerId customerId{}",customerId);
            MaintenanceDto dto = MaintenanceDto.builder()
                                               .customerId(customerId)
                                               .build();
            log.info("Created MaintenanceDto {}",dto);
             ResponseDTO responseDTO = customerWalletMaintenanceRepository.findCustomerAssociateByFcCustomerId(request, dto);
            return webClient.getFirstInstance(responseDTO, MaintenanceResponseDto.class);
        } catch (Exception e) {
            log.info("updateCustomerDefaultAccount() fails, reason: {}", e.getLocalizedMessage());
            throw new WebClientException(e.getMessage());
        }
    }

	private void setAddressfields(Map<String, Object> addressMap, CustomerAddressDTO address) {
		if (!StringUtils.isBlank(address.getCountry())) {
			addressMap.put(AddressRepository.COUNTRY, address.getCountry());
		}
		if (!StringUtils.isBlank(address.getCustomerPinCode())) {
			addressMap.put(AddressRepository.PIN_CODE, address.getCustomerPinCode());
		}
		if (!StringUtils.isBlank(address.getUnitNumber())) {
			addressMap.put(AddressRepository.UNIT_NUMBER, address.getUnitNumber());
		}
		if (!StringUtils.isBlank(address.getZoneNumber())) {
			addressMap.put(AddressRepository.ZONE_NUMBER, address.getZoneNumber());
		}
		if (!StringUtils.isBlank(address.getCustomerStreet())) {
			addressMap.put(AddressRepository.STREET_NUMBER, address.getCustomerStreet());
		}
		if (!StringUtils.isBlank(address.getCustomerCity())) {
			addressMap.put(AddressRepository.CITY, address.getCustomerCity());
		}
		if (!StringUtils.isBlank(address.getCustomerBuildingName())) {
			addressMap.put(AddressRepository.HOUSE_NO, address.getCustomerBuildingName());
		}

	}

	private CustomerProfile validateProfile(Long customerId) {
		if (customerId == null || customerId == 0) {
			log.info("validateProfile() fails, customerId is null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId); // Get from CORE
		if (profile == null) {
			log.info("validateProfile() fails, No profile for customerId: {}", customerId);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		return profile;
	}

	public ResponseEntity<Object> enableDisableBioDetails(HttpServletRequest request, @Valid EnableDisableBioDTO bio) {

		ResponseDTO data = null;
		try {
			log.info("Inside enableDisableBioDetails with bio: {}",bio);
			String customerId = request.getHeader(ApplicationConstants.CUSTOMER_ID);
			log.info("CustomerId from headers: {}",customerId);
			if(StringUtils.isEmpty(customerId) || "0".equals(customerId))
			{
				return new ResponseEntity<>(responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE), HttpStatus.OK);
			}
			UserDetail userDetail = null;
			boolean status = true;
			String username = Utility.fetchUserName(request);
			log.info("fetched username from request: {}",username);
			if (StringUtils.isNotBlank(username)) {
				
				userDetail = userDetailRepository.findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long.parseLong(customerId),
						username, username);
			} else {
				userDetail = userDetailRepository.findFirstByCustomerId(Long.parseLong(customerId));
			}
			log.info("fetched userDetail : {}",userDetail);
			if (userDetail == null) {
				log.info(LoggerConstants.USER_DETAILS_DOES_NOT_EXIST, customerId);
				return new ResponseEntity<>(responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE),
						HttpStatus.OK);
			}
			CustomerAuth customerAuthInstance = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			log.info("fetched customerAuthInstance : {}",customerAuthInstance);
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
				log.info("updating customerAuth : {}",customerAuthInstance);
				customerAuthRepository.update(authMap, customerAuthInstance);
				log.info("customerAuth updated : {}, going to revoke token for userdetailId : {}",customerAuthInstance,userDetail.getUserDetailId());

				//deleteToken(userDetail.getUserDetailId());
				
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

	public ResponseDTO update(String api, HttpServletRequest request, @Valid EmailDto emailDto) {
		Long requestId = Utility.getRequestId(request);
		if (emailDto == null || StringUtils.isBlank(emailDto.getEmail())) {
			log.info(
					ApplicationConstants.LOG_PREFIX
							+ "update() fails, Invalid Request, emailDto or email is null. emailDto :: {}",
					api, requestId, null, emailDto);
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		Long customerId = emailDto.getCustomerId();
		String email = emailDto.getEmail();
		if (Channel.APP.equals(Utility.getChannel(request))
				&& !StringUtils.isEmpty(request.getHeader(ApplicationConstants.CUSTOMER_ID)))
			customerId = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
		
		CustomerProfile profile = validateProfile(customerId);
		if(!verifyIfEmailExistsWithSameOrgType(profile,email)) {
			return responseDtoBuilder.build(ResponseCodeConstant.EMAIL_ALREDY_EXISTS_CODE);
		}
		log.info(ApplicationConstants.LOG_PREFIX + "Profile found", api, requestId, customerId);

		if (isEmailAlreadyVerified(email, profile)) {
			return responseDtoBuilder.build(ResponseCodeConstant.EMAIL_ALREADY_VERIFY_CODE);
		}
		log.info(ApplicationConstants.LOG_PREFIX + "New email update request for customer id {}", api, requestId,
				customerId, customerId);

		if (!ValidatorUtility.isValidEmail(email)) {
			log.info("Email address {} is invalid", email);
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_EMAIL_CODE);
		}
		log.info(ApplicationConstants.LOG_PREFIX + "Email address validation completed", api, requestId, customerId);

		profile.setEmail(email);
		Integer statusCode = ResponseCodeConstant.EMAIL_UPDATE_VERIFY_LINK_SUCCESS;

		String token = Utility.generateToken(String.valueOf(customerId), secret, emailTokenValidity);

		Timestamp startDate = DateUtility.getTimeStampFromDayCount(ApplicationConstants.ZERO);
		List<EmailVerifyRequestDTO> emailVerifyRequests = emailVerifyRequestRepository
				.findAllByCustomerIdAndCreatedOnGreaterThanEqualOrderByCreatedOnDesc(customerId);
		emailVerifyRequests = emailVerifyRequests.stream()
				.filter(req -> req.getCreatedOn().after(startDate) || req.getCreatedOn().equals(startDate))
				.collect(Collectors.toList());
		return updateEmailAndSendNotification(requestId, customerId, statusCode, api, profile, token,
				emailVerifyRequests);
	}

	private boolean verifyIfEmailExistsWithSameOrgType(CustomerProfile profile, String email) {
		CustomerProfile emailProfile = customerProfileRepository.findAllByUserSubTypeAndEmail(profile.getUserSubType(), email);
		return emailProfile==null;
	}

	private ResponseDTO updateEmailAndSendNotification(Long requestId, Long customerId, Integer statusCode, String api,
			CustomerProfile profile, String token, List<EmailVerifyRequestDTO> emailVerifyRequests) {
		log.info(ApplicationConstants.LOG_PREFIX + "updateEmailAndSendNotification() Started", api, requestId,
				customerId);
		try {
			ResponseDTO data;
			Integer sendEmailCount = 0;
			String appLanguage = profile.getAppLanguage() == null ? Language.en.name() : profile.getAppLanguage();
			if (emailVerifyRequests == null || emailVerifyRequests.size() < verifyMaxEmailCount) {
				EmailVerifyRequestDTO previousEmailVerifyRequest = null;

				if (emailVerifyRequests == null || emailVerifyRequests.isEmpty()) {
					sendEmailCount = 1;
				} else {
					sendEmailCount = emailVerifyRequests.size() + 1;
					previousEmailVerifyRequest = emailVerifyRequests.get(0);
					log.info(ApplicationConstants.LOG_PREFIX + "Previous request to be marked as expired {}", api,
							requestId, customerId, previousEmailVerifyRequest);
				}

				EmailVerifyRequestDTO newEmailVerifyRequest = EmailVerifyRequestDTO.builder().customerId(customerId)
						.token(token).isLinkExpired(false).isTokenExpired(false)
						.sendEmailCount(Long.valueOf(sendEmailCount)).build();
				addCustomerEmailRequest(profile, true, newEmailVerifyRequest, previousEmailVerifyRequest);
				log.info(ApplicationConstants.LOG_PREFIX + "Customer Email Requests added sucessfully", api, requestId,
						customerId);
				// Email
				Map<String, String> map = new HashMap<>();
				map.put(EngagementConstants.BRAND_NAME, brandName);
				map.put(EngagementConstants.URL, emailVerificationUrl + token + "&" + appLanguage);
				map.put(EngagementConstants.CUST_NAME, profile.getFirstName());
				map.put(EngagementConstants.IPAY_IMG_URL, iPayImgUrl);

				engagementMasterService.sendEmailSmsAsync(requestId, LanguagesEnum.valueOf(appLanguage),
						EngagementConstants.EMAIL_LINK_VERIFICATION_BODY, profile, map, emailTokenValidity);
				log.info(ApplicationConstants.LOG_PREFIX + "Email and SMS sent successfully", api, requestId,
						customerId);

				// Send In-app Notification
				notificationService.addNotificationToQueue(requestId, profile, emailTokenValidity);
				log.info(ApplicationConstants.LOG_PREFIX + "In-app notification sent successfully", api, requestId,
						customerId);

				Object[] params = new Object[] { emailTokenValidity };
				data = responseDtoBuilder.build(statusCode, params);

			} else {
				log.info(ApplicationConstants.LOG_PREFIX
						+ "email verification encountered errors: sent verify link exceed count");
				data = responseDtoBuilder.build(ResponseCodeConstant.VERIFY_EMAIL_REQUEST_EXCEED);
			}

			log.info(ApplicationConstants.LOG_PREFIX + "updateEmailAndSendNotification() Completed", api, requestId,
					customerId);
			return data;
		} catch (Exception e) {
			log.info(
					ApplicationConstants.LOG_PREFIX_EXCEPTION
							+ "updateEmailAndSendNotification() while email verification. Error :: {}",
					api, requestId, customerId, e.getMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	/**
	 * @param emailDto
	 * @param profile
	 * @return
	 */
	private boolean isEmailAlreadyVerified(String newEmail, CustomerProfile profile) {
		return profile.getEmail() != null && profile.getEmail().equalsIgnoreCase(newEmail)
				&& Boolean.TRUE.equals(profile.getIsEmailVerified());
	}

	/**
	 * @param profile
	 * @param isUpdateEmail
	 * @param newRequest
	 * @param previousRequest
	 */
	private void addCustomerEmailRequest(CustomerProfile profile, boolean isUpdateEmail,
			EmailVerifyRequestDTO newEmailVerifyRequest, EmailVerifyRequestDTO previousEmailVerifyRequest) {
		log.info("Entry into addCustomerEmailRequest for CustomerId {}", newEmailVerifyRequest.getCustomerId());
		if (isUpdateEmail) {
			Map<String, Object> map = new HashMap<>();
			map.put(EMAIL_VERIFICATION_DATE, null);
			map.put(IS_EMAIL_VERIFIED, false);
			map.put(EMAIL, profile.getEmail());
			customerProfileRepository.update(map, profile);
			log.info("Customer nationality : {}", profile.getCustomerNationality());
			if (!"QATAR".equalsIgnoreCase(profile.getCustomerNationality())) {
				log.info("customer nationality is non Qatari, going to call moengage customer PII API");
				notificationService.callMoengageCustomerPIIAPI(profile,
						utility.getCorrelationIdForNextCall(ApplicationConstants.CUSTOMER_PROFILE_SERVICE));
				log.info("moengage customer PII API called successfully");
			}
			notificationService.callMoengageCustomerPIIAPI(profile,
					utility.getCorrelationIdForNextCall(ApplicationConstants.CUSTOMER_PROFILE_SERVICE));
		}
		emailVerifyRequestRepository.save(newEmailVerifyRequest);
		if (previousEmailVerifyRequest != null) {
			Map<String, Object> map = new HashMap<>();
			map.put(LINK_EXPIRED, true);
			map.put(LINK_EXPIRED_TIME, new Timestamp(System.currentTimeMillis()));
			emailVerifyRequestRepository.update(map, previousEmailVerifyRequest);
		}
		log.info("CustomerId {} ,Email request saved successfully", newEmailVerifyRequest.getCustomerId());
	}

	private boolean checkIfMobileAlreadyRegisteredWithOtherOrg(String mobile) {
		Optional<List<CustomerProfile>> profile = Optional
				.ofNullable(customerProfileRepository.findAllByUserTypeAndMobile(UserType.ORGANIZATION, mobile));
		if (profile.isPresent())
			return CollectionUtils.isNotEmpty(profile.get());
		return false;
	}

	private void deleteToken(Long userDetailId) {

		List<OauthAccessToken> oauthAccessTokenList = oauthAccessTokenRepository.findAllByUserDetailId(userDetailId);
		log.info("oauthAccessTokenList size : {}", oauthAccessTokenList.size());
		for (OauthAccessToken oauthAccessToken : oauthAccessTokenList) {
			oauthAccessTokenRepository.delete(oauthAccessToken);
		}
		log.info("Delete Access Token Ended");

	}

}
