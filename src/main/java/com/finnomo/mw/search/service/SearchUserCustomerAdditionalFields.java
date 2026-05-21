package com.finnomo.mw.search.service;

import java.lang.reflect.Field;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AdditionalFieldsDTO;
import com.finnomo.mw.dto.CustomerProfileCompletionDTO;
import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.EcrRegistration;
import com.finnomo.mw.dto.RekycCheckDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.WalletVelocityDto;
import com.finnomo.mw.enums.EcrStatus;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.MessageService;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class SearchUserCustomerAdditionalFields implements SearchUserService {

	@Autowired
	private AddressRepository addressRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;

	@Autowired
	CustomerKycRepository customerKycRepository;
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;
	@Autowired
	private MessageService messageService;

	@Autowired
	private WebClient webClient;

	@Autowired
	private WebClientUtility webClientUtility;

	@Autowired
	private Utility utility;

	@Value("${brand.name}")
	private String brandName;

	@Value("${kyc.pre.expiry.inapp.period}")
	private Integer kycPreExpiryPeriod;

	@Value("${kyc.pre.grace.inapp.period}")
	private Integer kycPreGracePeriod;

	@Value("${app.uri.ios}")
	private String appUriIos;
	@Value("${app.uri.android}")
	private String appUriAndroid;

	@Value("${core.velocity.url}")
	String coreVelocityUrl;

	@Value("${qid.kyc.grace.period}")
	private Integer qidKycGracePeriod;

	@Value("${passport.kyc.grace.period}")
	private Integer passportKycGracePeriod;

	@Value("${gccid.kyc.grace.period}")
	private Integer gccidKycGracePeriod;

	private static final ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	@Value("${txn.dormant.acct.day.count}")
	private Integer txnDormantAccDayCount;
	@Value("${kyc.dormant.acct.day.count}")
	private Integer kycDormantAccDayCount;
	@Value("${pre.app.dormant.notification.days}")
	private Integer dormancyPreNoticeDays;
	@Value("${kyc.check.dormancy}")
	private Boolean kycCheckForDormancy;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		try {

			Boolean isRfiRequired = false;
			String rfiMessage = "";
			Boolean isBiometricEnabled = false;
			AdditionalFieldsDTO additionalFieldsDTO = null;
			Long customerId = profile.getCustomerId();

			UserType userType = profile.getUserType();
			UserSubType userSubType = profile.getUserSubType();

			log.info("Fetching all wallet limit comfiguration for customerId: {}, userType: {}, userSubType: {}",
					customerId,
					userType, userSubType);

			String coreVelocityApi = coreVelocityUrl + APIConstants.VELOCITY + APIConstants.WALLET;
			WalletVelocityDto walletVelocityDto = WalletVelocityDto.builder().userType(userType)
					.userSubType(userSubType).customerId(customerId).build();

			UserDetail userDetailData = userDetailRepository.findFirstByCustomerId(customerId);
			CustomerAuth customerAuth = null;
			if (userDetailData != null) {
				customerAuth = customerAuthRepository.findByUserDetailId(userDetailData.getUserDetailId());
			}
			String walletLimit = executePostRequest(coreVelocityApi, walletVelocityDto);
			isBiometricEnabled = customerAuth != null ? customerAuth.getIsBiometricEnabled() : Boolean.FALSE;
			List<Address> customerAddressLst = addressRepository.findAllByCustomerId(customerId);
			List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
					.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(customerId, true);
			Date dateOfBirth = profile.getDateOfBirth();
			StringBuilder sb = new StringBuilder();
			if (!CollectionUtils.isEmpty(rfiFields)) {
				for (CustomerRFIFields rfiField : rfiFields) {
					sb.append(rfiField.getRfiFieldName());
					sb.append(", ");
				}

				isRfiRequired = true;
				rfiMessage = messageService.getMessage(
						String.valueOf(ResponseCodeConstant.RFI_MESSAGE), new Object[] { profile.getResidentId(),
								profile.getMobile(), sb.substring(0, sb.length() - 2), brandName },
						Utility.getLocale(Utility.getRequestLang(request)));

			}

			additionalFieldsDTO = AdditionalFieldsDTO.builder().isBiometricEnabled(isBiometricEnabled)
					.isRfiRequired(isRfiRequired)
					.profileCompletionIndex(getProfileCompletionDetails(request, APIConstants.ADDITIONAL_FIELDS,
							profile, customerAddressLst))
					.rfiRequiredMessage(rfiMessage).dateOfBirth(dateOfBirth).build();
			if (walletLimit != null) {
				log.info("customer wallet limit is search is : {}", walletLimit);
				additionalFieldsDTO.setWalletLimit(walletLimit);
			}

			// check if customer is applicable for re-kyc
			checkForReKyc(profile, additionalFieldsDTO);
			setExpiryStatus(profile, additionalFieldsDTO);
			setKycRejectionParams(request, profile, additionalFieldsDTO);
			setECRParams(profile, additionalFieldsDTO);
			// pdd69
			if (customerAuth != null && !"DORMIAT".equalsIgnoreCase(customerAuth.getAccountLockType()))
				setDormancyMessage(request, profile, additionalFieldsDTO);
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);

			customerSearchMasterDataObject.setAdditionalFields(additionalFieldsDTO);
		} catch (Exception e) {
			log.error("Exception occured:{}", e);
		}
	}

	private void setECRParams(CustomerProfile profile, AdditionalFieldsDTO additionalFieldsDTO) {
		log.info("setECRParams method started for customerId: {}", profile.getCustomerId());
		EcrRegistration ecrRegistration = utility.fetchEcrRegistration(profile.getCustomerId());
		if (ecrRegistration != null && EcrStatus.PROV_KYC_PENDING.equals(ecrRegistration.getStatus())) {
			additionalFieldsDTO.setIsEcrCustomer(true);
		}
	}

	private void setDormancyMessage(HttpServletRequest request, CustomerProfile profile,
			AdditionalFieldsDTO additioalFieldsDTO) {
		try {
			Long customerId = profile.getCustomerId();
			int txnPreWindow = Math.max(txnDormantAccDayCount - dormancyPreNoticeDays, 1);
			int kycPreWindow = Math.max(kycDormantAccDayCount - dormancyPreNoticeDays, 1);
			int txnOneDayWindow = Math.max(txnDormantAccDayCount - 1, 1);
			int kycOneDayWindow = Math.max(kycDormantAccDayCount - 1, 1);
			log.info(
					"customerId: {}, txnPreWindow: {},kycPreWindow: {},txnOneDayWindow: {},kycOneDayWindow: {},txnDormantAccDayCount: {},kycDormantAccDayCount: {},dormancyPreNoticeDays: {}",
					customerId,
					txnPreWindow, kycPreWindow, txnOneDayWindow, kycOneDayWindow, txnDormantAccDayCount,
					kycDormantAccDayCount, dormancyPreNoticeDays);
			// 1-day remaining window only
			ResponseDTO day1 = webClientUtility.getDataFromCoreWithCriteria("/v1/dormancy/check/customer",
					Collections.emptyList(),
					Map.of("txnDays", txnOneDayWindow, "kycDays", kycOneDayWindow, "customerId", customerId,
							"kycCheckForDormancy", kycCheckForDormancy));
			if (day1 != null && day1.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE
					&& Boolean.TRUE.equals(objectMapper.convertValue(day1.getData(), Boolean.class))) {
				log.info("customer is 1 day away from dormancy, setting one-day message.");
				additioalFieldsDTO.setDormancyMessage(
						messageService.getMessage(ResponseCodeConstant.PRE_DORMANCY_TOMORROW_MESSAGE));
				return;
			}
			// Generic pre-window message
			ResponseDTO resp = webClientUtility.getDataFromCoreWithCriteria("/v1/dormancy/check/customer",
					Collections.emptyList(),
					Map.of("txnDays", txnPreWindow, "kycDays", kycPreWindow, "customerId", customerId,
							"kycCheckForDormancy", kycCheckForDormancy));
			log.info("dormancy check response: {}", resp);
			if (resp != null && resp.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE && resp.getData() != null) {
				Boolean isPreDormant = objectMapper.convertValue(resp.getData(), Boolean.class);
				if (Boolean.TRUE.equals(isPreDormant)) {
					log.info("customer is pre dormant, setting dormancy message.");
					additioalFieldsDTO.setDormancyMessage(
							messageService.getMessage(ResponseCodeConstant.PRE_DORMANCY_POPUP_MESSAGE));
				}
			}
		} catch (Exception e) {
			log.info("Exception occurred in setDormancyMessage : {}", ExceptionUtils.getStackTrace(e));
		}
	}

	private void checkForReKyc(CustomerProfile profile, AdditionalFieldsDTO additionalFieldsDTO) {
		try {
			ResponseDTO respDTO = webClientUtility
					.callMwViaPostAPI(
							MWBaseUrlType.ACC_REG, APIConstants.REKYC_CHECK, RekycCheckDTO.builder()
									.mobile(profile.getMobile()).customerId(profile.getCustomerId().toString()).build(),
							null);
			log.info("rekyc check response form reg : {}", respDTO);
			if (respDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
				log.info("rekyc check form reg failed.");
			} else {
				RekycCheckDTO rekycCheckDTO = objectMapper.convertValue(respDTO.getData(), RekycCheckDTO.class);
				log.info("rekycCheckDTO : {}", rekycCheckDTO);
				if (rekycCheckDTO != null && Boolean.TRUE.equals(rekycCheckDTO.getIsApplicableForReKyc())) {
					String reKycThresholdDate = rekycCheckDTO.getRekycThreshold();

					DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
					DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
					String formattedDate = LocalDateTime.parse(reKycThresholdDate, inputFormatter)
							.format(outputFormatter);
					System.out.println("Formatted Date: " + formattedDate);

					log.info("customer with mobile : {} has to do re kyc", profile.getMobile());
					additionalFieldsDTO.setReKycMessage(messageService.getMessage(ResponseCodeConstant.REKYC_MESSAGE,
							formattedDate));
				}
			}
		} catch (Exception e) {
			log.info("Exception occurred in checkForReKyc : {}", ExceptionUtils.getStackTrace(e));
			log.info("continue for other checks");
		}

	}

	private String executePostRequest(String url, WalletVelocityDto requestObject) {

		try {
			url = url + APIConstants.MAX_WALLET_BALANCE_LIMIT;
			log.info("Executing post request for url: {}, with request-object :{}", url, requestObject);

			Mono<ResponseEntity<String>> responseMono = webClient.post()
					.uri(url)
					.body(BodyInserters.fromValue(requestObject))
					.retrieve()
					.toEntity(String.class);

			ResponseEntity<String> responseEntity = responseMono.block();

			log.info("Response from core-velocity: {}", responseEntity);

			return responseEntity != null ? responseEntity.getBody() : null;

		} catch (Exception e) {
			log.error("Exception-occurred", e);
			return null;

		}
	}

	private void setExpiryStatus(CustomerProfile profile, AdditionalFieldsDTO additionalFieldsDTO) {
		Long customerId = profile.getCustomerId();
		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(customerId, true);
		if (customerKyc == null)
			return;
		// pdd69
		if (KycStatus.PENDING.equals(customerKyc.getKycStatus())) {
			log.info("kyc is pending, setting kyc pending message.");
			additionalFieldsDTO
					.setKycPendingMessage(messageService.getMessage(ResponseCodeConstant.KYC_PENDING_MESSAGE));
		}
		Object[] args = new Object[3];
		args[0] = profile.getResidentIdType();
		args[1] = customerKyc.getRidExpiryDate().toLocalDate()
				.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		log.info("printing argument : {} ", args[1]);
		Date idExpiryDate;
		Long daysCount;

		if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)) {
			if (profile.getQatarVisaExpiryDate() == null || profile.getPassPortExpiryDate() == null)
				return;

			idExpiryDate = profile.getPassPortExpiryDate();
			additionalFieldsDTO.setIdExpiry(idExpiryDate);
			daysCount = DateUtility.getidExpiringDays(idExpiryDate);
			log.info("handleExpiryStatus for passport with additionalFieldsDTO: {} and daysCount: {}",
					additionalFieldsDTO, daysCount);
			handleExpiryStatus(profile, additionalFieldsDTO, args, customerKyc, daysCount);
			log.info("additionalFieldsDTO after handleExpiryStatus for passport: {}", additionalFieldsDTO);
			// Passport-specific visa expiry check
			if (DateUtility.getidExpiringDays(profile.getQatarVisaExpiryDate()) < 0) {
				additionalFieldsDTO.setVisaExpiryStatus(2);
				Object[] visa = { "VISA" };
				if (additionalFieldsDTO.getRidExpiryStatus() != 2)
					additionalFieldsDTO.setExpiryStatusMessage(
							messageService.getMessage(ResponseCodeConstant.ID_IS_EXPIRED, visa));
			} else {
				additionalFieldsDTO.setVisaExpiryStatus(0);
			}
		} else {
			if (customerKyc.getRidExpiryDate() == null)
				return;

			idExpiryDate = customerKyc.getRidExpiryDate();
			additionalFieldsDTO.setIdExpiry(idExpiryDate);
			daysCount = DateUtility.getidExpiringDays(idExpiryDate);
			log.info("handleExpiryStatus for qid/gccid with additionalFieldsDTO: {} and daysCount: {}",
					additionalFieldsDTO, daysCount);
			handleExpiryStatus(profile, additionalFieldsDTO, args, customerKyc, daysCount);
		}
	}

	private void handleExpiryStatus(CustomerProfile profile, AdditionalFieldsDTO dto, Object[] args,
			CustomerKyc customerKyc, Long daysCount) {

		Integer gracePeriod = getGracePeriod(profile.getResidentIdType());
		Timestamp expiryWithGracePeriod = DateUtility.addDaysToTimeStamp(gracePeriod,
				new Timestamp(customerKyc.getRidExpiryDate().getTime()));
		String expiryWithGracePeriodString = expiryWithGracePeriod.toLocalDateTime()
				.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")
						.withLocale(Locale.ENGLISH));
		log.info("expiryWithGracePeriod: {}", expiryWithGracePeriodString);
		args[2] = expiryWithGracePeriodString;
		log.info("args: {}", args);
		if (daysCount >= kycPreExpiryPeriod) {
			log.info("id is active.");
			dto.setRidExpiryStatus(0);
			dto.setExpiryStatusMessage(messageService.getMessage(
					ResponseCodeConstant.KYC_STATUS, new Object[] { customerKyc.getKycStatus() }));

		} else if (daysCount > 0) {
			log.info("id is about to expire.");
			dto.setRidExpiryStatus(1);
			dto.setExpiryStatusMessage(
					messageService.getMessage(ResponseCodeConstant.ID_IS_ABOUT_EXPIRE, args));

		} else if (daysCount == 0) {
			log.info("id is expired today.");
			dto.setRidExpiryStatus(2);
			dto.setExpiryStatusMessage(
					messageService.getMessage(ResponseCodeConstant.ID_IS_EXPIRED, args));

		} else {
			log.info("id is expired.");
			dto.setRidExpiryStatus(2);

			long daysSinceExpiry = Math.abs(daysCount);
			long daysUntilGraceEnds = gracePeriod - daysSinceExpiry;
			log.info("idType: {}, daysSinceExpiry: {}, gracePeriod: {}, daysUntilGraceEnds: {}",
					profile.getResidentIdType(), daysSinceExpiry, gracePeriod, daysUntilGraceEnds);

			if (daysUntilGraceEnds <= kycPreGracePeriod && daysUntilGraceEnds > 0) {
				log.info("id is about to expire with grace period.");
				dto.setExpiryStatusMessage(messageService.getMessage(
						ResponseCodeConstant.ID_IS_ABOUT_EXPIRE_WITH_GRACE, args));
			} else if (daysSinceExpiry >= gracePeriod) {
				log.info("id is expired with grace period.");
				dto.setExpiryStatusMessage(messageService.getMessage(
						ResponseCodeConstant.ID_IS_EXPIRED_WITH_GRACE, args));
			} else {
				log.info("id is expired, but not in pregrace threshold yet.");
				dto.setRidExpiryStatus(0);
				dto.setExpiryStatusMessage(messageService.getMessage(
						ResponseCodeConstant.KYC_STATUS, new Object[] { customerKyc.getKycStatus() }));
			}
		}
	}

	private Integer getGracePeriod(ResidentIdType residentIdType) {
		switch (residentIdType) {
			case QID:
				return qidKycGracePeriod;
			case PASSPORT:
				return passportKycGracePeriod;
			case GCCID:
				return gccidKycGracePeriod;
			default:
				return 0;
		}
	}

	private Integer getProfileCompletionDetails(HttpServletRequest request, String api, CustomerProfile profile,
			List<Address> customerAddressLst) {
		Long requestId = Utility.getRequestId(request);
		try {
			log.info(ApplicationConstants.LOG_PREFIX + " GetProfileCompletionDetails started", api, requestId,
					profile.getCustomerId());

			CustomerProfileCompletionDTO customerProfileCompletionDTO = CustomerProfileCompletionDTO.builder().build();
			BeanUtils.copyProperties(profile, customerProfileCompletionDTO);
			if (!CollectionUtils.isEmpty(customerAddressLst)) {
				for (Address customerAddress : customerAddressLst) {
					if (AddressTypeEnum.PRIMARY.equals(customerAddress.getAddressType())) {
						if (StringUtils.isEmpty(customerAddress.getCity())
								&& StringUtils.isEmpty(customerAddress.getCountry())
								&& StringUtils.isEmpty(customerAddress.getPinCode())
								&& StringUtils.isEmpty(customerAddress.getStreetNumber())) {
							customerProfileCompletionDTO.setPermanentAddress(null);
						} else {
							customerProfileCompletionDTO.setPermanentAddress(true);
						}
					} else if (AddressTypeEnum.SECONDARY.equals(customerAddress.getAddressType())) {
						if (StringUtils.isEmpty(customerAddress.getHouseNo())
								&& StringUtils.isEmpty(customerAddress.getStreetNumber())
								&& StringUtils.isEmpty(customerAddress.getUnitNumber())
								&& StringUtils.isEmpty(customerAddress.getZoneNumber())) {
							customerProfileCompletionDTO.setCurrentAddress(null);
						} else {
							customerProfileCompletionDTO.setCurrentAddress(true);
						}
					}
				}
			}
			log.info(
					ApplicationConstants.LOG_PREFIX
							+ " GetProfileCompletionDetails >>> customerProfileCompletionDTO : {}",
					api, requestId, profile.getCustomerId(), customerProfileCompletionDTO);
			Integer totalRequiredFields = 0;
			Integer totalRequiredNotNullFields = 0;
			Integer completionPercentage = 0;
			for (Field field : customerProfileCompletionDTO.getClass().getDeclaredFields()) {
				totalRequiredFields++;
				field.setAccessible(true);
				if (field.get(customerProfileCompletionDTO) != null)
					totalRequiredNotNullFields++;
			}
			if (totalRequiredFields != 0)
				completionPercentage = totalRequiredNotNullFields * 100 / totalRequiredFields;
			log.info(ApplicationConstants.LOG_PREFIX
					+ " GetProfileCompletionDetails >>> totalFields : {}, totalNotNullFields : {}, completionPercentage : {}",
					api, requestId, profile.getCustomerId(), totalRequiredFields, totalRequiredNotNullFields,
					completionPercentage);

			return completionPercentage;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " GetProfileCompletionDetails errors: {}", api, requestId,
					profile.getCustomerId(), e.getMessage());
			return null;
		}
	}

	private void setKycRejectionParams(HttpServletRequest request, CustomerProfile profile,
			AdditionalFieldsDTO additionalFieldsDTO) {

		log.info("inside setKycRejectionParams with profile : {} and additionalFieldsDTO : {}", profile,
				additionalFieldsDTO);
		int failureCounter = 0;
		List<CustomerKyc> customerKycList = customerKycRepository
				.findAllByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
		CustomerKyc kyc1;

		kyc1 = customerKycList.get(0);
		if (kyc1.getKycStatus().equals((KycStatus.FAILURE))) {
			log.info("First kyc is FAILURE");
			for (CustomerKyc customerKyc : customerKycList) {
				// Consecutive 3 failure condition
				if ((failureCounter < 3 && customerKyc.getKycStatus().equals(KycStatus.SUCCESS))
						|| (failureCounter == 3))
					break;
				else if (failureCounter < 3 && customerKyc.getKycStatus().equals(KycStatus.FAILURE))
					++failureCounter;
			}
			log.info("failure counter: {}", failureCounter);
			String deviceType = request.getHeader(ApplicationConstants.DEVICE_TYPE);
			Object[] args = null;
			if ("ios".equalsIgnoreCase(deviceType)) {
				args = new Object[] { appUriIos, profile.getResidentIdType() };
			} else {
				args = new Object[] { appUriAndroid, profile.getResidentIdType() };
			}
			if (failureCounter < 3) {
				additionalFieldsDTO.setCanKYCbeResubmittedViaApp(true);

				additionalFieldsDTO.setKycRejectionMessage(
						messageService.getMessage((ResponseCodeConstant.REJECTED_KYC_CAN_BE_RESUBMITTED_VIA_APP),
								args));
			} else {
				// // Three time failure
				additionalFieldsDTO.setCanKYCbeResubmittedViaApp(false);

				additionalFieldsDTO.setKycRejectionMessage(
						messageService.getMessage((ResponseCodeConstant.REJECTED_KYC_CANNOT_BE_RESUBMITTED_VIA_APP),
								args));
			}
		}

	}

}
