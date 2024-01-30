package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.AdditionalDataFieldConstant;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.MWWebCallUrls;
import com.finnomo.mw.constants.MerchantTxnIdentifierConstants;
import com.finnomo.mw.constants.PersonalIdentifierContants;
import com.finnomo.mw.constants.QRCodeConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AdditionalDataField;
import com.finnomo.mw.dto.LocationUpdateDTO;
import com.finnomo.mw.dto.MerchantTxnIdentifier;
import com.finnomo.mw.dto.ModuleNameDTO;
import com.finnomo.mw.dto.PersonalIdentifier;
import com.finnomo.mw.dto.QRCodeAttributes;
import com.finnomo.mw.dto.QRCodeDataResponseDTO;
import com.finnomo.mw.dto.QRCodeTag;
import com.finnomo.mw.dto.QrCoreDTO;
import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.VelocityDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.enums.QrStatus;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.grpc.controller.LocationUpdateController;
import com.finnomo.mw.model.CountryNationalityA2A3Model;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.KarawaPayments;
import com.finnomo.mw.model.TerminalDetails;
import com.finnomo.mw.repo.CountryNationalityA2A3ModelRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.KarawaPaymentsRepository;
import com.finnomo.mw.repo.QrCodeRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.service.ChannelAbstract;
import com.finnomo.mw.service.QRService;
import com.finnomo.mw.util.AmountUtility;
import com.finnomo.mw.util.QRCodeUtil;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service(value = "merchantQRCodeService")
public class QRServiceImpl implements QRService {
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private ChannelFactory channelFactory;
	@Autowired
	private WebClientUtility webClientUtility;
	@Autowired
	private TerminalRepository terminalRepository;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private CountryNationalityA2A3ModelRepository countryNationalityRepository;
	@Autowired
	private QrCodeRepository qrCodeRepository;

    @Autowired
    private KarawaPaymentsRepository karawaPaymentsRepository;
    
    @Autowired
    private LocationUpdateController updateLocationDetails;
    
    @Autowired
	private WebClient.Builder webClientBuilder;

	@Value("${qcb.participant.id}")
	private String bicCode;

	@Value("${qr.code.merchant.city}")
	private String qrMerchantCity;

	@Value("${vodafone.comm.settlemet.credit.acc.currency}")
	private String currency;
	
	@Value("${mw.velocity.url}")
	private String mwVelocityUrl;
	@Value("${card.operation.tag.value}")
	private String cardQrTag;
	
	@SuppressWarnings("unchecked")
	@Override
	public ResponseDTO generateQRCode(HttpServletRequest request, QrDTO qrDTO, String api,Map<String, String> headers) {
		
		Long requestId=Utility.getRequestId(request);
		Channel channel=Utility.getChannel(request);
		log.info("Inside generateQRCode with requestId : {},dto : {} and headers : {}",requestId,qrDTO,headers.toString());
		try
		{
			//CR261
			updateLocation(qrDTO, request);
			ChannelAbstract channelAbstract=validateGenerateQrRequest(qrDTO,headers);
			qrDTO=channelAbstract.setQRRequestAtttibutes(qrDTO,headers);
			setOtherAttributes(qrDTO);
			log.info("qrDTO after channel wise request setting :{}",qrDTO);

			//call velocity check api to validate user
			VelocityDTO velocityDTO=VelocityDTO.builder().identifier(qrDTO.getId().toString()).build();
			ResponseDTO userValidationResp=webClientUtility.validateUser(CoreAPIConstants.USER_VALIDATION, velocityDTO);
			ValidatorUtility.isNotNull(userValidationResp, userValidationResp.getStatusCode());
			if(userValidationResp.getStatusCode()<ResponseCodeConstant.SUCCESS_CODE)
			{
				log.info("user validation failed. Response received from core velocity check : {}",userValidationResp);
				return userValidationResp;
			}
			log.info("user validation passed. Response received from core velocity check : {}",userValidationResp);
			
			CustomerProfile cp=customerProfileRepository.findByCustomerIdAndUserType(qrDTO.getId(),UserType.TERMINAL.equals(qrDTO.getQrCodeFor())?UserType.STORE:qrDTO.getQrCodeFor());
			if(cp==null)
				throw new OnboardException(ResponseCodeConstant.PROFILE_DOES_NOT_EXIST_CODE);
			
			Double parsedAmount = AmountUtility.convertAmount(qrDTO.getDecryptedAmount());
			if (Channel.POS.equals(channel)) {
				userValidationResp = qrCodeAmountValidation(request, qrDTO);
				ValidatorUtility.isNotNull(userValidationResp, userValidationResp.getStatusCode());
				if (userValidationResp.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
					log.info("transaction validation failed. Response received from core velocity limit check : {}",
							userValidationResp);
					return userValidationResp;
				} else {
					Object responseData = userValidationResp.getData();
					if (responseData instanceof List) {
						List<Map<String, String>> velocityLimitResp = (List<Map<String, String>>) responseData;
						if (velocityLimitResp == null || velocityLimitResp.isEmpty()) {
							throw new OnboardException(ResponseCodeConstant.FAILURE_CODE);
						}
						Map<String, String> p2mVelocityLimit = velocityLimitResp.get(0);
						String minTxnAmount = p2mVelocityLimit.get("minTxnAmount");
						String maxTxnAmount = p2mVelocityLimit.get("maxTxnAmount");
						if (Double.valueOf(minTxnAmount) > parsedAmount) {
							return responseDTOBuilder.build(ResponseCodeConstant.MIN_TXN_AMOUNT_BREACHED);
						} else if (parsedAmount > Double.valueOf(maxTxnAmount)) {
							return responseDTOBuilder.build(ResponseCodeConstant.MAX_TXN_AMOUNT_REACHED);
						}
					}
				}
			}
			ResponseDTO generateQRResponse = generateQR(channel, qrDTO, parsedAmount, cp);
			if (generateQRResponse.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
				return generateQRResponse;
			}

			byte[] qrCode = (byte[]) generateQRResponse.getData();
			qrDTO.setQrCode(new String(Base64.getEncoder().encode(qrCode)));
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, qrDTO);
		}
		catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Generating QRCode encountered errors: {}",
					api, requestId, qrDTO.getId(), e.getMessage());
			throw e;
		}
		
	}

	private ResponseDTO qrCodeAmountValidation(HttpServletRequest request, QrDTO qrDTO) {
		ResponseDTO responseEntity = null;
		try {
			String customerId = request.getHeader(ApplicationConstants.CUSTOMER_ID);
			String userType = request.getHeader(ApplicationConstants.USER_TYPE);
			String userSubType = request.getHeader(ApplicationConstants.USER_SUB_TYPE);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.add(ApplicationConstants.CUSTOMER_ID, customerId);
			headers.add(ApplicationConstants.USER_TYPE, userType);
			headers.add(ApplicationConstants.USER_SUB_TYPE, userSubType);
		
			String url = mwVelocityUrl.concat(ApplicationConstants.TRANSACTION_VELOCITY_LIMIT);
			List<TransactionType> moduleNameTxn = new ArrayList<>();
			moduleNameTxn.add(TransactionType.PEER_TO_MERCHANT);
			ModuleNameDTO moduleName = new ModuleNameDTO();
			moduleName.setModuleName(moduleNameTxn);
			log.info("Rest call to URl : {}, METHOD: {}, HEADERS : {}, REQUESTBODY: {}", url, HttpMethod.POST, headers, moduleName);
			
			responseEntity = webClientBuilder.build().post().uri(url).headers(httpHeaders -> httpHeaders.addAll(headers)).
					bodyValue(moduleName).retrieve()
					.bodyToMono(ResponseDTO.class).block();
			webClientUtility.checkCoreException(responseEntity);
			log.info("NotifyPOS Response : {} ", responseEntity);
			return responseEntity;
		} catch (Exception e) {
			log.info("Error in NotifyPOS : {} ", e.getMessage());
			return null;
		}
	}

	private ChannelAbstract validateGenerateQrRequest(QrDTO qrDTO, Map<String, String> headers) {
		
		
		log.info("validating qr request,qrDTO : {} ",qrDTO);
		if(!headers.containsKey(ApplicationConstants.CHANNEL) 
				|| StringUtils.isEmpty(headers.get(ApplicationConstants.CHANNEL)))
			throw new OnboardException(ResponseCodeConstant.INVALID_HEADERS);

		ChannelAbstract channelAbstract=channelFactory.getChannel(Channel.valueOf(headers.get(ApplicationConstants.CHANNEL)));
		if(channelAbstract==null)
			throw new OnboardException(ResponseCodeConstant.INVALID_HEADERS);
		
		if(qrDTO.getQrType()==null || (QRType.DYNAMIC.equals(qrDTO.getQrType()) && qrDTO.getAmount()==null))
			throw new OnboardException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		return channelAbstract;
	}

	private void setOtherAttributes(QrDTO qrDTO) {
		
		//set default currency if null in request
		if(StringUtils.isEmpty(qrDTO.getCurrencyCode()))
			qrDTO.setCurrencyCode("QAR");		
		if(QRType.STATIC.equals(qrDTO.getQrType()))
			qrDTO.setDecryptedAmount(1.00);
		if(UserType.TERMINAL.equals(qrDTO.getQrCodeFor()))
		{
			TerminalDetails terminal=terminalRepository.findByTerminalId(qrDTO.getId());
			if(terminal==null || terminal.getStoreId()==null)
			{
				log.info("Either terminal details not found or store id not present for terminal, terminalId: {}",qrDTO.getId());
				throw new OnboardException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}
			qrDTO.setId(terminal.getStoreId());
			qrDTO.setStoreId(terminal.getStoreId());
			qrDTO.setTerminalId(terminal.getTerminalId());
			qrDTO.setOrgId(terminal.getParentOrganizationId());
		}
		else if(UserType.STORE.equals(qrDTO.getQrCodeFor()))
		{
			CustomerProfile store=customerProfileRepository.findByCustomerIdAndUserType(qrDTO.getId(),qrDTO.getQrCodeFor());
			qrDTO.setOrgId(store.getParentCustomerId());
			qrDTO.setStoreId(qrDTO.getId());
		}
		else if(UserType.ORGANIZATION.equals(qrDTO.getQrCodeFor()))
		{
			qrDTO.setOrgId(qrDTO.getId());
		}
	}

	private ResponseDTO generateQR(Channel channel, QrDTO qrDTO, Double actualAmount, CustomerProfile cp) {

		QRCodeAttributes qrCode = new QRCodeAttributes();
		log.info("Profile Instance for QR code Generation : {}", cp);
		Map<String, QRCodeTag> qrCodeAttributeNameTagMap = QRCodeConstants.getQRCodeConstantsMap();
		// user name
		String userName = cp.getFirstName() + " "
				+ (!StringUtils.isBlank(cp.getMiddelName()) ? cp.getMiddelName() + " "
						: "")
				+ (!StringUtils.isBlank(cp.getLastName()) ? cp.getLastName() : "");

		QRCodeTag payLoadTag = qrCodeAttributeNameTagMap.get(QRCodeConstants.PAYLOAD_FORMAT_INDICATOR);
		payLoadTag.setValue("01");
		qrCode.setPayloadFormatIndicator(payLoadTag);

		// point of initiation
		QRCodeTag initiationTag = qrCodeAttributeNameTagMap.get(QRCodeConstants.POINT_OF_INITIATION_METHOD);
		String initiationTagValue = "1"+ (QRType.STATIC.equals(qrDTO.getQrType()) ? "1" : "2");
		initiationTag.setValue(initiationTagValue);
		qrCode.setPointOfInitiationMethod(initiationTag);

		if (Channel.APP.equals(channel) && UserType.CUSTOMER.equals(qrDTO.getQrCodeFor())) {

			// personal identifier
			QRCodeTag identifierTag = qrCodeAttributeNameTagMap.get(QRCodeConstants.PERSONAL_IDENTIFIER);
			PersonalIdentifier personalIdentifier = (PersonalIdentifier) identifierTag;

			QRCodeTag mobileIdentifierTag = PersonalIdentifierContants.getPersonalIdentifierContantsMap()
					.get(PersonalIdentifierContants.MOBILE_NO);
			mobileIdentifierTag.setValue(cp.getMobile());
			personalIdentifier.setMobileNumber(mobileIdentifierTag);

			// name on id
			QRCodeTag nameOnId = PersonalIdentifierContants.getPersonalIdentifierContantsMap()
					.get(PersonalIdentifierContants.NAME_ON_ID);
			String nameOnIdValue = userName.substring(0,
					(userName.length() < QRCodeConstants.NAMEONID_TAG_LENGTH) ? userName.length()
							: QRCodeConstants.NAMEONID_TAG_LENGTH);
			nameOnId.setValue(nameOnIdValue);
			personalIdentifier.setNameOnID(nameOnId);

			qrCode.setPersonalIdentifier(personalIdentifier);
		}

		qrCode = getMerchantRelatedTags(qrCode, channel, qrCodeAttributeNameTagMap, cp, qrDTO);

		if (qrCode == null)
			return responseDTOBuilder.build(ResponseCodeConstant.INCOMPLETE_PROFILE);

		if (QRType.DYNAMIC.equals(qrDTO.getQrType())) {
			DecimalFormat df = new DecimalFormat("0.00");
			df.setMaximumFractionDigits(2);

			String rialAmount = String.valueOf(df.format(actualAmount));
			// Set Transaction Amount //
			QRCodeTag txnAmount = qrCodeAttributeNameTagMap.get(QRCodeConstants.TRANSACTION_AMOUNT);
			txnAmount.setValue(rialAmount);
			qrCode.setTransactionAmount(txnAmount);

			// TRANSACTION_CURRENCY_CODE
			QRCodeTag transactionCurrency = qrCodeAttributeNameTagMap
					.get(QRCodeConstants.TRANSACTION_CURRENCY_CODE);
			transactionCurrency.setValue(currency);
			qrCode.setTransactionCurrencyCode(transactionCurrency);

			// VALUE_OF_CONVENIENCE_FEE_FIXED
			QRCodeTag convenienceFeeFixed = qrCodeAttributeNameTagMap
					.get(QRCodeConstants.VALUE_OF_CONVIENCE_FEE_FIXED);

			convenienceFeeFixed.setValue(qrDTO.getDecryptedFee().toString());
			qrCode.setValueOfConvenienceFeeFixed(convenienceFeeFixed);
		}

		// MERCHANT_NAME_OR_BENEFICIARY_NAME
		QRCodeTag nameCodeTag = qrCodeAttributeNameTagMap.get(QRCodeConstants.MERCHANT_NAME_OR_BENEFICIARY_NAME);
		Integer nameCodeTagLength = nameCodeTag.getLength();
		String userNameVal = "";
		if (userName.length() <= nameCodeTagLength)
			userNameVal = userName;
		else
			userNameVal = userName.substring(0, nameCodeTagLength);

		nameCodeTag.setValue(userNameVal.trim());
		qrCode.setMerchantNameOrBeneficiaryName(nameCodeTag);
		
		String stringQrCode = QRCodeUtil.getQRCodeObjectString(qrCode);
		byte[] qrCodeArr = QRCodeUtil.getQRCodeBytes(stringQrCode);
		if(qrCodeArr == null || qrCodeArr.length == 0) {
			log.info("Exception while generating qr code. QR  Code byte array is null or empty");
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
		// save qrCode in string format in DB
		QrCoreDTO qrCodeObject = new QrCoreDTO();
		qrCodeObject.setCustomerId(cp.getCustomerId());
		qrCodeObject.setQrCodeVal(stringQrCode);
		qrCodeObject.setQrCodeStatus(QrStatus.ACTIVE);
		ResponseDTO responseDTO=webClientUtility.saveQR(CoreAPIConstants.SAVE_QR,qrCodeObject);
		log.info("Response from save QR: {} ", responseDTO);
		log.info("QR saved in core : {} ", objectMapper.convertValue(responseDTO.getData(),QrCoreDTO.class));

		log.info("QR Code : {} ", qrCodeArr);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, qrCodeArr);
	} 
	
	public QRCodeAttributes getMerchantRelatedTags(QRCodeAttributes qrCode, Channel channel,
			Map<String, QRCodeTag> qrCodeAttributeNameTagMap, CustomerProfile profileInstance, QrDTO qrDTO) {

		log.info("Inside getMerchantRelatedTags with qrCode: {}", qrCode);
		// COUNTRY_CODE
		QRCodeTag countryCode = qrCodeAttributeNameTagMap.get(QRCodeConstants.COUNTRY_CODE);

		// MERCHANT_CITY
		QRCodeTag merchantCity = qrCodeAttributeNameTagMap.get(QRCodeConstants.MERCHANT_CITY);
		
		log.info("Inside getMerchantRelatedTags, fetching country code for nationality: {}", profileInstance.getCustomerNationality());
		String country="QA";
		if(profileInstance.getCustomerNationality()!=null)
		{
			CountryNationalityA2A3Model countryNationality = countryNationalityRepository.findByCountryNationalityIgnoreCase(profileInstance.getCustomerNationality());
			if(countryNationality==null || countryNationality.getCountryA2Code()==null)
				throw new OnboardException(ResponseCodeConstant.INVALID_NATIONALITY);
			else
				country =countryNationality.getCountryA2Code();
		}
		log.info("Inside getMerchantRelatedTags, country code: {} found for nationality: {}",country, profileInstance.getCustomerNationality());
		
		// MERCHANT_CATEGORY_CODE
		QRCodeTag merchantCategoryCode = qrCodeAttributeNameTagMap.get(QRCodeConstants.MERCHANT_CATEGORY_CODE);

		// MERCHANT_TXN_IDENTIFIER
		QRCodeTag merchantTxnIdentifier = qrCodeAttributeNameTagMap.get(QRCodeConstants.MERCHANT_TXN_IDENTIFIER);
		MerchantTxnIdentifier merchantIdentifier = (MerchantTxnIdentifier) merchantTxnIdentifier;

		// MERCHANT_REF
		QRCodeTag organisationId = MerchantTxnIdentifierConstants.getMerchantTxnIdentifierConstantsMap()
				.get(MerchantTxnIdentifierConstants.MERCHANT_REF);

		// MERCHANT_IDENTIFIER
		QRCodeTag merchantIdentifierTag = MerchantTxnIdentifierConstants.getMerchantTxnIdentifierConstantsMap()
				.get(MerchantTxnIdentifierConstants.MERCHANT_IDENTIFIER);

		// MERCHANT_ID
		QRCodeTag merchantId = qrCodeAttributeNameTagMap.get(QRCodeConstants.MERCHANT_ID);

		if (!UserType.CUSTOMER.equals(qrDTO.getQrCodeFor()) && Channel.APP.equals(channel)) {
			organisationId.setValue(String.valueOf(profileInstance.getMobile()));
			merchantIdentifier.setMerchantRef(organisationId);

			merchantIdentifierTag.setValue(profileInstance.getServiceNumber());
			merchantIdentifier.setMerchantIdentifier(merchantIdentifierTag);

			merchantId.setValue(getMerchantId(profileInstance));

			qrCode.setMerchantId(merchantId);
			qrCode.setMerchantTxnIdentifier(merchantIdentifier);

			if (!Optional.ofNullable(country).isPresent()) {
				log.info("getMerchantRelatedTags, no country found for nationality: {} ",
						profileInstance.getCustomerNationality());
				return null;
			}

			countryCode.setValue(country);
			qrCode.setCountryCode(countryCode);

			merchantCity.setValue(qrMerchantCity);
			qrCode.setMerchantCity(merchantCity);

			merchantCategoryCode.setValue(profileInstance.getServiceNumber().substring(2, 6));
			qrCode.setMerchantCategoryCode(merchantCategoryCode);
		}

		if (Channel.WEB.equals(channel) || Channel.POS.equals(channel)) {

			if (!Optional.ofNullable(country).isPresent()) {
				log.info("getMerchantRelatedTags, no country found for nationality: {} ",
						profileInstance.getCustomerNationality());
				return null;
			}

			// COUNTRY_CODE
			countryCode.setValue(country);
			qrCode.setCountryCode(countryCode);

			// MERCHANT_CITY
			merchantCity.setValue(qrMerchantCity);
			qrCode.setMerchantCity(merchantCity);
			
			setMerchantId(qrDTO,organisationId,merchantIdentifier,merchantId,profileInstance,qrCode,qrCodeAttributeNameTagMap);

			merchantCategoryCode.setValue(profileInstance.getServiceNumber().substring(2, 6));
			qrCode.setMerchantCategoryCode(merchantCategoryCode);

			merchantIdentifierTag.setValue(profileInstance.getServiceNumber());
			merchantIdentifier.setMerchantIdentifier(merchantIdentifierTag);

			qrCode.setMerchantTxnIdentifier(merchantIdentifier);
		}

		return qrCode;

	}
	
	private void setMerchantId(QrDTO qrDTO, QRCodeTag organisationId, MerchantTxnIdentifier merchantIdentifier,
			QRCodeTag merchantId, CustomerProfile profileInstance, QRCodeAttributes qrCode, Map<String, QRCodeTag> qrCodeAttributeNameTagMap) {
		// ORGANISATION_ID
		if ((qrDTO.getQrCodeFor().equals(UserType.ORGANIZATION)
				|| qrDTO.getQrCodeFor().equals(UserType.STORE)
				|| qrDTO.getQrCodeFor().equals(UserType.TERMINAL))
				&& qrDTO.getOrgId()!=null) {

			organisationId.setValue(profileInstance.getMobile());
			merchantIdentifier.setMerchantRef(organisationId);
			merchantId.setValue(getMerchantId(profileInstance));

		}

		// STORE_ID
		if ((qrDTO.getQrCodeFor().equals(UserType.STORE)
				|| qrDTO.getQrCodeFor().equals(UserType.TERMINAL))
				&& qrDTO.getStoreId()!=null) {
			QRCodeTag merchantRef = MerchantTxnIdentifierConstants.getMerchantTxnIdentifierConstantsMap()
					.get(MerchantTxnIdentifierConstants.MERCHANT_REF);

			merchantRef.setValue(profileInstance.getMobile());
			merchantIdentifier.setMerchantRef(merchantRef);
			merchantId.setValue(getMerchantId(profileInstance));
		}

		// TERMINAL_ID
		if (qrDTO.getQrCodeFor().equals(UserType.TERMINAL)
				&& qrDTO.getTerminalId()!=null) {
			QRCodeTag additionalDataField = qrCodeAttributeNameTagMap.get(QRCodeConstants.ADDITIONAL_DATA_FIELD);

			AdditionalDataField additionalField = (AdditionalDataField) additionalDataField;

			QRCodeTag terminalId = AdditionalDataFieldConstant.getAdditionalDataFieldConstantsMap()
					.get(AdditionalDataFieldConstant.TERMINAL_ID);
			terminalId.setValue(qrDTO.getTerminalId().toString());

			additionalField.setTerminalId(terminalId);
			qrCode.setAdditionalDataField(additionalField);
			merchantId.setValue(getMerchantId(profileInstance));
			qrCode.setMerchantId(merchantId);
		}

	}

	public String getMerchantId(CustomerProfile profile) {

		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(bicCode);
		stringBuilder.append("-");
		stringBuilder.append(profile.getServiceNumber()==null?"":profile.getServiceNumber());
		return stringBuilder.toString();
	}

	@Override
	public ResponseDTO parseQRCode(HttpServletRequest request, @Valid QrDTO qrDTO, String api,Map<String, String> headers) {

		Long requestId=Utility.getRequestId(request);
		Long customerId = Long.parseLong(headers.get(ApplicationConstants.CUSTOMER_ID.toLowerCase()));
		if(customerId==null || StringUtils.isEmpty(qrDTO.getQrCode()))
			throw new OnboardException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		log.info("Inside parseQRCode with qrDTO: {} ",qrDTO);
		qrDTO.setQrType(QRType.GENERIC);
		
		String language = request.getHeader(ApplicationConstants.LANGUAGE_NAME);
		Locale locale = Utility.getLocale(language);
		try {
			log.info(ApplicationConstants.LOG_PREFIX + "API:{}, RequestId:{}", api, requestId,
					customerId);
			//call velocity check api to validate user
			VelocityDTO velocityDTO=VelocityDTO.builder().identifier(customerId.toString()).build();
			ResponseDTO userValidationResp=webClientUtility.validateUser(CoreAPIConstants.USER_VALIDATION, velocityDTO);
			ValidatorUtility.isNotNull(userValidationResp, userValidationResp.getStatusCode());
			if(userValidationResp.getStatusCode()<ResponseCodeConstant.SUCCESS_CODE)
			{
				log.info("user validation failed. Response received from core velocity check : {}",userValidationResp);
				return userValidationResp;
			}
			log.info("user validation passed. Response received from core velocity check : {}",userValidationResp);
			
			CustomerProfile profileInstance=customerProfileRepository.findByCustomerIdAndUserType(customerId,UserType.valueOf(headers.get(ApplicationConstants.USER_TYPE.toLowerCase())));
			
			if (profileInstance == null || !profileInstance.getIsEnabled())
				throw new OnboardException(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);

			QRCodeAttributes qrCodeAttributes = QRCodeUtil.parseQRCodeString(qrDTO.getQrCode());
			
			String merchantId = qrCodeAttributes != null
					? qrCodeAttributes.getMerchantNameOrBeneficiaryName().getValue()
					: "";
			Object[] args = { merchantId };

			QrCoreDTO savedQrCode = qrCodeRepository.findFirstByQrCodeValOrderByCreatedDateTimeDesc(qrDTO.getQrCode());
			log.info("Response from get QR: {} ", savedQrCode);
			
			if (savedQrCode != null && QrStatus.USED.equals(savedQrCode.getQrCodeStatus())) {
					return responseDTOBuilder.build(ResponseCodeConstant.ALREADY_USED_QR_CODE, args, locale);
			}
			log.info(ApplicationConstants.LOG_PREFIX + " QRCode Attrib:{}",api, requestId,
					customerId, qrCodeAttributes);
			if (null == qrCodeAttributes) {
                return getQRInValidResponse(qrDTO,requestId,customerId);
			} else {
				qrCodeAttributes.setQrCodeId(savedQrCode !=null ? savedQrCode.getQrCodeId() : null);
				qrDTO.setGenericQRCodeData(qrCodeAttributes);
				return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, qrDTO);
			}

		} catch (Exception e) {

			log.error(ApplicationConstants.LOG_PREFIX + "parse qr  errors: {}", api, requestId,
					customerId, e);
			return responseDTOBuilder.build(ResponseCodeConstant.INVALID_QR_CODE, qrDTO);
		}
	
	}

    private ResponseDTO getQRInValidResponse(QrDTO qrDTO, Long requestId, Long customerId) {
        if (qrDTO.getIsGallery() == null || !qrDTO.getIsGallery()) {
            log.info(ApplicationConstants.LOG_PREFIX + " QRCode IsGallery:{}", APIConstants.PARSE_QRCODE_V2,
                    requestId, customerId, qrDTO.getIsGallery());
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_QR_CODE,
                    qrDTO);
        } else {
            log.info(ApplicationConstants.LOG_PREFIX + " QRCode IsGallery:{}", APIConstants.PARSE_QRCODE_V2,
                    requestId, customerId, true);
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_GALLERY_QR_CODE,
                    qrDTO);
        }
    }

    @Override
    public ResponseDTO fetchKarawaQRCodeDetailsV2(HttpServletRequest request, QrDTO qrCodeDTO, String api, Long requestId, Long customerId) {
        String qrCodeString = qrCodeDTO.getQrCode();
        int startIndex = 43;
        int endIndex = qrCodeString.length();
        KarawaPayments karawaPayments = new KarawaPayments();
        QRCodeDataResponseDTO qrCodeDataResponse = new QRCodeDataResponseDTO();
        try {
            log.info(ApplicationConstants.LOG_PREFIX + " fetch KarwaQRCodeDetailsV2 started!", api, requestId, customerId);

            String[] arr = qrCodeString.substring(startIndex, endIndex).split(",");

            if (arr[0] == null || arr[1] == null || arr[2] == null || arr[3] == null) {
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_KARAWA_QR_CODE);
            }
            karawaPayments.setData(arr[0]);
            karawaPayments.setFare(Double.parseDouble(arr[1]));
            karawaPayments.setTripId(arr[2]);
            if (arr[3].equals("1")) {
                karawaPayments.setTripType(KarawaPayments.TripType.KERB);
            }
            if (arr[3].equals("2")) {
                karawaPayments.setTripType(KarawaPayments.TripType.BOOKING);
            }
            karawaPayments.setCreatedDateTime(new Timestamp(System.currentTimeMillis()));
            log.info(ApplicationConstants.LOG_PREFIX + "KARWA-UTILITY Payments before saving : {}", api, requestId, customerId, karawaPayments);
            karawaPaymentsRepository.save(karawaPayments);
            log.info(ApplicationConstants.LOG_PREFIX + " Karwa QRCodeDetailsV2 with karwaQRCodeId {} " +
                    "saved successfully!",api, requestId, customerId, karawaPayments.getKarawaQRCodeId());

            qrCodeDataResponse.setQrCodeType(QRType.KARWA);
            qrCodeDataResponse.setKarawaQRCodeData(karawaPayments);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, qrCodeDataResponse);

        } catch (Exception ex) {
            log.info("RequestId:{} , Exception while fetching Karwa QR code details -> {}", requestId,
                    ex.getMessage());
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_KARAWA_QR_CODE);
        }
    }

	@Override
	public ResponseDTO getValidQRResponse(HttpServletRequest request, QrDTO qrDTO, Map<String, String> headers, String api, Long requestID, Long customerId) {
		String apiQRCode = qrDTO != null && qrDTO.getQrCode() != null ? qrDTO.getQrCode() : ApplicationConstants.BLANK;
		switch (qrDTO.getQrType()) {
			case WALLET_TRANSFER:
				log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for WALLET_TRANSFER QRCode", api, requestID, customerId);
				return  parseQRCode(request, qrDTO, api, headers);
			case KARWA:
				log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for KARWA QRCode", api, requestID, customerId);
				return fetchKarawaQRCodeDetailsV2(request, qrDTO, APIConstants.PARSE_QRCODE_V2, requestID, customerId);
			case GENERIC:
				if (apiQRCode.contains(ApplicationConstants.KARWA_QRCODE_URL_CHECK)) {
					log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for KARWA QRCode", APIConstants.PARSE_QRCODE_V2, requestID, customerId);
					return fetchKarawaQRCodeDetailsV2(request, qrDTO, APIConstants.PARSE_QRCODE_V2, requestID, customerId);
				}else if(apiQRCode.contains(cardQrTag)) {
					log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for DEBIT_CARD_REG QRCode. Req :: {}", api,
							requestID, customerId, qrDTO);
					return parseQRCode(request, qrDTO, api, requestID, customerId);
				} else {
					log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for GENERIC QrCode", api, requestID, customerId);
					return parseQRCode(request, qrDTO, APIConstants.PARSE_QRCODE_V2, headers);
				}
			default:
				log.info(ApplicationConstants.LOG_PREFIX + " INVALID QrCode", api, requestID, customerId);
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_QR_CODE,
						HttpStatus.BAD_REQUEST);
		}
	}

	private ResponseDTO parseQRCode(HttpServletRequest request, QrDTO qrDTO, String api, Long requestId,
			Long customerId) {
		try {
			ResponseDTO responseDTO = webClientUtility.callMwViaPostAPI(MWBaseUrlType.WPS,
					MWWebCallUrls.FETCH_DEBIT_CARD_QR_CODE+customerId, qrDTO, webClientUtility.getHeaders(request));
			log.info(ApplicationConstants.LOG_PREFIX + "responseDTO from WPS ms on FETCH_WPS_CARD_DETAILS :: {}",
					api, requestId, null, responseDTO);
			return responseDTO;
		}catch(Exception e) {
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private void updateLocation(QrDTO qrDTO, HttpServletRequest request) {
		String agentId = Utility.getAgentId(request).toString();
		if (null != qrDTO.getTerminalId() || !ObjectUtils.isEmpty(agentId)) {
			log.info("updating location");
			UserType userType = !ObjectUtils.isEmpty(agentId) ? UserType.AGENT : UserType.TERMINAL;
			String id = null == agentId ? qrDTO.getTerminalId().toString() : agentId;
			LocationUpdateDTO locationDTO = LocationUpdateDTO.builder().userType(userType).id(id)
					.ip(Utility.getIPAddress(request)).deviceId(Utility.getDeviceId(request))
					.lastLatitude(Utility.getLatitude(request)).lastLongitude(Utility.getLongitude(request)).build();
			updateLocationDetails.updateLocationDetails(locationDTO);
		}
	}
}
