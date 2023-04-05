package com.finnomo.mw.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CBConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.XmlRequestDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.RegulatoryRequestType;
import com.finnomo.mw.enums.RequestType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.model.RegulatoryRequestSteps;
import com.finnomo.mw.repo.CountryNationalityA2A3ModelRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.RegulatoryRequestRepository;
import com.finnomo.mw.repo.RegulatoryRequestStepsRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.IdGeneration;
import com.finnomo.mw.util.QcbUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class QCBServiceImpl implements QCBService {

	@Value("${qcb.message.id.prefix}")
	private String qcbMessageIdPrefix;

	@Value("${qcb.participant.id}")
	private String qcbParticipantId;

	@Value("${qcb.country.code}")
	private String qcbCountryCode;

	@Value("${qcb.customer.account.regcode}")
	private String qcbCustomerAccountRegcodePrefix;

	@Value("${qcb.msisdn.prefix}")
	private String qcbMsisdnPrefix;
	@Autowired
	private Producer producer;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	RegistrationTicketService registrationTicketService;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private MQRequestService mqRequestService;

	@Autowired
	private RegulatoryRequestStepsRepository qcbRequestStepRepository;

	@Autowired
	private RegulatoryRequestRepository requestDetailsRepo;

	@Autowired
	private CountryNationalityA2A3ModelRepository countryNationalityA2A3Repository;

	@Override
	public boolean closeCustomerAtQcb(RegulatoryRequest qcbRequest, CustomerProfile profile) {
		try {
			Boolean isRecordClosed = false;
			Boolean isAccountClosed = false;

			if (!(qcbRequest.getRegulatoryRequestStep() == null || qcbRequest.getRegulatoryRequestStep().isEmpty())) {
				isRecordClosed = QcbUtility.isRecordClosed(qcbRequest.getRegulatoryRequestStep());
				isAccountClosed = QcbUtility.isAccountClosed(qcbRequest.getRegulatoryRequestStep());
			}
			if (qcbRequest.getAction().equals(ActionType.CLOSE_RECORD)) {
				isAccountClosed = true;
			}
			log.info(
					"RequestId:{}, QCB customer closing process started for customerId {} with isRecordClosed : {} , isAccountClosed : {} ",
					qcbRequest.getRequestId(), profile.getCustomerId(), isRecordClosed, isAccountClosed);

			// Closing customer account.
			if (Boolean.FALSE.equals(isAccountClosed)) {
				closeCustomerAccount(qcbRequest, profile);
			} else {
				// Closing customer record
				if (Boolean.FALSE.equals(isRecordClosed)) {
					closeCustomerRecord(qcbRequest, profile);

					log.info("RequestId:{}, QCB customer record closed for customerId {} with record status : {}",
							qcbRequest.getRequestId(), profile.getCustomerId(), isRecordClosed);
				} else {
					qcbRequest.setStatus(ThirdPartyStatus.SUCCESS);
					saveQcbRequestDetails(qcbRequest);
					// TODO
					// if (profile.getUserType().equals(UserType.STORE)) {
					// responseDTO = storeService.deleteStore(profile.getReferenceId());
					// log.info("RequestId:{}, Response for Store deletion from BO {} for customerId
					// {} , storeId {}",
					// qcbRequest.getRequestId(), responseDTO, profile.getCustomerId(),
					// profile.getReferenceId());
					// }
					log.info("RequestId:{}, QCB customer closing process completed successfully for customerId {} ",
							qcbRequest.getRequestId(), profile.getCustomerId());
				}
			}
			return true;
		} catch (Exception e) {
			log.error("Error occured while closing customer at QCB : {}", e);
			return false;
		}
	}

	private void closeCustomerAccount(RegulatoryRequest qcbRequest, CustomerProfile profile) {

		log.info("RequestId:{}, Closing Customer Account for customer : {}", qcbRequest.getRequestId(),
				profile.getCustomerId());
		// Account close request
		String requestId = qcbMessageIdPrefix + IdGeneration.getEightDigitRandomNumber();

		XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().requestId(requestId)
				.requestType(RequestType.ACCOUNT_CLOSING).messageId(requestId).messageCreateDateTime(new Date())
				.participantId(qcbParticipantId).customerId(profile.getCustomerId())
				.accountServiceNumber(QcbUtility.getQcbAccountServiceNumber(profile, qcbMsisdnPrefix))
				.accountType(QcbUtility.getQcbAccountType(profile))
				.accountRegistrationCode(profile.getQcbAccountRegistrationId()).build();
		qcbRequest.setStatus(ThirdPartyStatus.PENDING);
		qcbRequest = saveQcbRequestDetails(qcbRequest);
		updateQcbRequestStep(qcbRequest, RequestType.ACCOUNT_CLOSING, ThirdPartyStatus.PENDING, null);
		pushQCBRequest(qcbRequest, xmlRequestDTO, RequestType.ACCOUNT_CLOSING);
	}

	@Override
	public RegulatoryRequest recordQcbRequestDetails(Long requestId, String module, ActionType qcbAction,
			Long customerId, String transactionId, Object dto) {
		String dtoJson = null;
		String dtoType = null;
		if (dto != null) {
			Gson gson = new Gson();
			dtoJson = gson.toJson(dto);
			dtoType = dto.getClass().getTypeName();
		}
		return RegulatoryRequest.builder().requestId(requestId).moduleName(module).action(qcbAction)
				.status(ThirdPartyStatus.INPROCESS).customerId(customerId).retryCounter(0).dtoType(dtoType)
				.dtoData(dtoJson).transactionId(transactionId).build();
	}

	@Override
	public void closeCustomerRecord(RegulatoryRequest qcbRequest, CustomerProfile profile) {

		log.info("RequestId:{}, Closing Customer Record for customer : {}", qcbRequest.getRequestId(),
				profile.getCustomerId());
		String a2CountryCode = countryNationalityA2A3Repository
				.findByCountryNationalityIgnoreCase(profile.getCustomerNationality()).getCountryA2Code();
		// Record close request
		String requestId = qcbMessageIdPrefix + IdGeneration.getEightDigitRandomNumber();

		XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().requestId(requestId)
				.requestType(RequestType.RECORD_CLOSING).messageId(requestId).messageCreateDateTime(new Date())
				.participantId(qcbParticipantId).customerId(profile.getCustomerId())
				.qcbCustomerId(QcbUtility.getQcbCustomerId(profile))
				.customerIdType(QcbUtility.getIdentificationType(profile)).customerIdIssuingCountryCode(
						QcbUtility.getQcbIdIssuingCountryCode(profile, qcbCountryCode, a2CountryCode))
				.build();
		qcbRequest.setStatus(ThirdPartyStatus.PENDING);
		qcbRequest = saveQcbRequestDetails(qcbRequest);
		updateQcbRequestStep(qcbRequest, RequestType.RECORD_CLOSING, ThirdPartyStatus.PENDING, null);
		pushQCBRequest(qcbRequest, xmlRequestDTO, RequestType.RECORD_CLOSING);
	}

	private void updateQcbRequestStep(RegulatoryRequest qcbRequest, RequestType type, ThirdPartyStatus status,
			String message) {
		try {
			if (qcbRequest != null) {
				RegulatoryRequestSteps qcbRequestStep = RegulatoryRequestSteps.builder()
						.requestDetailsId(qcbRequest.getId()).requestType(type).status(status).message(message)
						.creationTimestamp(DateUtility.getCurrentTimeStamp())
						.updateTimestamp(DateUtility.getCurrentTimeStamp()).build();
				qcbRequestStepRepository.saveAndFlush(qcbRequestStep);
			}
		} catch (Exception e) {
			log.error(CBConstants.EXCEPTION_LOG, ExceptionUtils.getStackTrace(e));
		}
	}

	private void pushQCBRequest(RegulatoryRequest qcbRequest, XmlRequestDTO xmlRequestDTO, RequestType requestType) {
		try {
			mqRequestService.pushRequest(qcbRequest.getRequestId(), xmlRequestDTO);
		} catch (Exception e) {
			log.error(CBConstants.EXCEPTION_REQUEST_LOG, requestType, ExceptionUtils.getStackTrace(e));
			qcbRequest.setStatus(ThirdPartyStatus.PENDING);
			qcbRequest = saveQcbRequestDetails(qcbRequest);
			updateQcbRequestStep(qcbRequest, requestType, ThirdPartyStatus.PENDING, null);
		}
	}

	@Override
	public RegulatoryRequest saveQcbRequestDetails(RegulatoryRequest qcbRequest) {
		try {
			qcbRequest.setRegulatoryRequestType(RegulatoryRequestType.QCB);
			return requestDetailsRepo.saveAndFlush(qcbRequest);
		} catch (Exception e) {
			log.error(CBConstants.EXCEPTION_LOG, ExceptionUtils.getStackTrace(e));
		}
		return null;
	}

	@Override
	@Async
	public void processQCBRegistrationRequest(Long requestId, Channel channel, RegulatoryRequest qcbRequest,
			CustomerProfile profile) {
		qcbRegistrationRequest(requestId, channel, qcbRequest, profile);
	}

	private void qcbRegistrationRequest(Long requestId, Channel channel, RegulatoryRequest qcbRequest,
			CustomerProfile profile) {

//		CustomerProfile profile = customerProfileRepository.findByCustomerId(qcbRequest.getCustomerId());

		if (profile == null) {
			log.info("RequestId:{}, No profile found for customer id : {}", qcbRequest.getRequestId(),
					qcbRequest.getCustomerId());
			qcbRequest.setStatus(ThirdPartyStatus.PENDING);
			saveQcbRequestDetails(qcbRequest);
			return;
		}

		if (qcbRequest.getAction().equals(ActionType.REGISTRATION)) {
			profile = updateQcbStatusInProfile(profile, ThirdPartyStatus.PENDING);
		}

		Boolean isRecordOpen = false;
		if (!(qcbRequest.getRegulatoryRequestStep() == null || qcbRequest.getRegulatoryRequestStep().isEmpty())) {
			isRecordOpen = QcbUtility.isRecordOpen(qcbRequest.getRegulatoryRequestStep());
		}

		if (Boolean.FALSE.equals(isRecordOpen))
			openCustomerRecord(qcbRequest, profile);
		else {
			Boolean isAccountOpen = false;
			isAccountOpen = QcbUtility.isAccountOpen(qcbRequest.getRegulatoryRequestStep());
			if (Boolean.FALSE.equals(isAccountOpen)) {
				openCustomerAccount(qcbRequest, profile);
			} else
				proceedForRegistration(requestId, channel, qcbRequest, profile);
		}

	}

	@Override
	public ResponseDTO proceedForRegistration(Long requestId, Channel channel, RegulatoryRequest qcbRequest,
			CustomerProfile profile) {
		ResponseDTO responseDTO = null;
		qcbRequest.setStatus(ThirdPartyStatus.SUCCESS);
		saveQcbRequestDetails(qcbRequest);

		profile = updateQcbStatusInProfile(profile, ThirdPartyStatus.SUCCESS);

		qcbRequestSuccessLogic(qcbRequest, profile);
		String ticket = null;
		// TODO ticketing system call
//		registrationTicketService.createRegistrationTicket(qcbRequest.getRequestId(), channel, profile);
		log.info("RequestId:{}, RegistrationTicket successfully created for customerId {} ", qcbRequest.getRequestId(),
				profile.getCustomerId());
		if (profile.getUserType().equals(UserType.CUSTOMER) || profile.getUserType().equals(UserType.STORE)
				|| profile.getUserType().equals(UserType.ORGANIZATION)) {
			if (profile.getUserType().equals(UserType.STORE)) {
				log.info("RequestId:{}, QCB customer checks for Store for customerId {} ", qcbRequest.getRequestId(),
						profile.getCustomerId());
				CustomerProfile store = customerProfileRepository.findByCustomerId(profile.getParentCustomerId());
				sendStoreCreationEmailSMS(requestId, store, EngagementConstants.SUCCESS_STORE_CREATION);
				// TODO
				// responseDTO = storeService.activateStore(profile.getReferenceId());
				log.info("RequestId:{}, Response for Store activation from BO {} for customerId {} , storeId {}",
						qcbRequest.getRequestId(), responseDTO, profile.getCustomerId(), profile.getReferenceId());
			} else if (profile.getUserType().equals(UserType.ORGANIZATION)) {
				log.info("RequestId:{}, QCB customer checks for Organization for organizationId {} ",
						qcbRequest.getRequestId(), profile.getCustomerId());
				sendOrgCreationEmailSMS(qcbRequest.getRequestId(), ticket, profile);
			}
		} else {
			log.info("RequestId:{}, QCB customer Aml checks completed successfully for Organization, customerId {} ",
					qcbRequest.getRequestId(), profile.getCustomerId());
			orgCommunicationsOnSuccess(qcbRequest.getRequestId(), profile);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return responseDTO;
	}

	@Async
	private void orgCommunicationsOnSuccess(Long requestId, CustomerProfile profile) {
		QueueDTO notificationDTO = QueueDTO.builder().customerId(profile.getCustomerId()).lang(profile.getAppLanguage())
				.requestId(requestId).build();
		notificationDTO.setCodeConstant(EngagementConstants.ORG_SUCCESS_AML_CODE);
		producer.sendEmailAndSmsToTopic(notificationDTO);
	}

	private void openCustomerRecord(RegulatoryRequest qcbRequest, CustomerProfile profile) {
		log.info(LoggerConstants.LOG_PREFIX + " Opening customer record", ActionType.REGISTRATION,
				qcbRequest.getRequestId(), profile.getCustomerId());

		// Record open request
		String requestId = qcbMessageIdPrefix;

		if (qcbRequest.getMessageId() == null) {
			requestId += IdGeneration.getEightDigitRandomNumber();
		} else {
			requestId = qcbRequest.getMessageId();
		}

		log.info("RequestId:{}, Opening Customer Record for customer : {}", qcbRequest.getRequestId(),
				profile.getCustomerId());

		qcbRequest.setMessageId(requestId);

		log.info("RequestId:{}, Opening Customer Record for customer : {}", qcbRequest.getRequestId(),
				profile.getCustomerId());

		String a2CountryCode = countryNationalityA2A3Repository
				.findByCountryNationalityIgnoreCase(profile.getCustomerNationality()).getCountryA2Code();

		XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().requestId(requestId)
				.requestType(RequestType.RECORD_OPENING).messageId(requestId).messageCreateDateTime(new Date())
				.participantId(qcbParticipantId).customerId(profile.getCustomerId())
				.qcbCustomerId(QcbUtility.getQcbCustomerId(profile))
				.customerIdIssuingCountryCode(
						QcbUtility.getQcbIdIssuingCountryCode(profile, qcbCountryCode, a2CountryCode))
				.customerIdType(QcbUtility.getIdentificationType(profile))
				.customerType(QcbUtility.getQcbCustomerType(profile)).customerName(profile.getFullName())
				.customerRegDate(profile.getDateOfBirth().toString()).mobileNumber(profile.getMobile())
				.countryCode(qcbCountryCode).build();
		qcbRequest.setStatus(ThirdPartyStatus.PENDING);
		qcbRequest = saveQcbRequestDetails(qcbRequest);
		updateQcbRequestStep(qcbRequest, RequestType.RECORD_OPENING, ThirdPartyStatus.PENDING, null);
		pushQCBRequest(qcbRequest, xmlRequestDTO, RequestType.RECORD_OPENING);
	}

	private void qcbRequestSuccessLogic(RegulatoryRequest qcbRequest, CustomerProfile profile) {

		// TODO ticketing and notification

		/*
		 * if
		 * (qcbRequest.getModuleName().equalsIgnoreCase(ModuleName.CLAIM_ACCOUNT.name())
		 * ) { if (qcbRequest.getQcbAction().equals(QcbAction.REGISTRATION)) {
		 * TicketDetailsModel ticketDetailsModel =
		 * ticketService.createTicket(qcbRequest.getId(), qcbRequest.getModuleName(),
		 * profile, CBConstants.TICKET_CLAIM_ACCOUNT, CBConstants.TICKET_CLAIM_ACCOUNT,
		 * CBConstants.TICKET_CLAIM_ACCOUNT, qcbRequest.getModuleName(),
		 * qcbRequest.getClass().getSimpleName(), qcbRequest.getId(),
		 * BORequestType.QCB_TECH_TICKET);
		 * 
		 * sendUpdateMobileNotificationSuccessBO(profile, qcbRequest,
		 * ticketDetailsModel.getTicketNumber(), true); } } else if
		 * (qcbRequest.getModuleName().equalsIgnoreCase(ModuleName.MOBILE_UPDATE_BO.name
		 * ())) { TicketDetailsModel ticketDetailsModel =
		 * ticketService.createTicket(qcbRequest.getId(), qcbRequest.getModuleName(),
		 * profile, CBConstants.TICKET_MOBILE_UPDATE_BO,
		 * CBConstants.TICKET_MOBILE_UPDATE_BO, CBConstants.TICKET_MOBILE_UPDATE_BO,
		 * qcbRequest.getModuleName(), qcbRequest.getClass().getSimpleName(),
		 * qcbRequest.getId(), BORequestType.QCB_TECH_TICKET);
		 * 
		 * sendUpdateMobileNotificationSuccessBO(profile, qcbRequest,
		 * ticketDetailsModel.getTicketNumber(), false); }
		 */
	}

	public void sendStoreCreationEmailSMS(Long requestId, CustomerProfile profileOrg, String status) {

		Map<String, Object> additionalFields = new HashMap<>();
		additionalFields.put("CR_NUMBER", profileOrg.getCommercialRegistrationNumber());
		QueueDTO notificationDTO = QueueDTO.builder().customerId(profileOrg.getCustomerId())
				.lang(profileOrg.getAppLanguage()).requestId(requestId).additionalFields(additionalFields).build();
		if (status.equals(EngagementConstants.PENDING_STORE_CREATION)) {
			notificationDTO.setCodeConstant(EngagementConstants.PENDING_STORE_CREATION);

		} else if (status.equals(EngagementConstants.SUCCESS_STORE_CREATION)) {
			notificationDTO.setCodeConstant(EngagementConstants.SUCCESS_STORE_CREATION);

		} else if (status.equals(EngagementConstants.REJECTED_STORE_CREATION)) {
			notificationDTO.setCodeConstant(EngagementConstants.REJECTED_STORE_CREATION);
		}
		producer.sendEmailAndSmsToTopic(notificationDTO);
	}

	@Override
	public void openCustomerAccount(RegulatoryRequest qcbRequest, CustomerProfile profile) {
		Boolean isAccountOpen = false;
		if (!(qcbRequest.getRegulatoryRequestStep() == null || qcbRequest.getRegulatoryRequestStep().isEmpty())) {
			isAccountOpen = QcbUtility.isAccountOpen(qcbRequest.getRegulatoryRequestStep());
		}
		if (Boolean.FALSE.equals(isAccountOpen)) {
			if (profile.getQcbAccountRegistrationId() == null) {
				Map<String, Object> updateParams = new HashMap<>();
				updateParams.put(CustomerProfileRepository.QCB_ACC_REG_ID,
						QcbUtility.getQcbCustomerAccountRegcode(1L, qcbCustomerAccountRegcodePrefix));
				profile = customerProfileRepository.update(updateParams, profile);

			}
			log.info("RequestId:{}, Opening Customer Account for customer : {}", qcbRequest.getRequestId(),
					profile.getCustomerId());
			// Account open request
			String requestId = qcbMessageIdPrefix + IdGeneration.getEightDigitRandomNumber();
			String a2CountryCode = countryNationalityA2A3Repository
					.findByCountryNationalityIgnoreCase(profile.getCustomerNationality()).getCountryA2Code();

			XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().requestId(requestId)
					.requestType(RequestType.ACCOUNT_OPENING).messageId(requestId).messageCreateDateTime(new Date())
					.participantId(qcbParticipantId).customerId(profile.getCustomerId())
					.qcbCustomerId(QcbUtility.getQcbCustomerId(profile))
					.customerIdType(QcbUtility.getIdentificationType(profile))
					.customerIdIssuingCountryCode(
							QcbUtility.getQcbIdIssuingCountryCode(profile, qcbCountryCode, a2CountryCode))
					.accountServiceNumber(QcbUtility.getQcbAccountServiceNumber(profile, qcbMsisdnPrefix))
					.accountType(QcbUtility.getQcbAccountType(profile))
					.accountRegistrationCode(profile.getQcbAccountRegistrationId()).accountIsBanked(false)
					.accountCurrency(CBConstants.QCB_CURRENCY).accountIsDefault(true).build();
			qcbRequest.setStatus(ThirdPartyStatus.PENDING);
			qcbRequest = saveQcbRequestDetails(qcbRequest);
			updateQcbRequestStep(qcbRequest, RequestType.ACCOUNT_OPENING, ThirdPartyStatus.PENDING, null);
			pushQCBRequest(qcbRequest, xmlRequestDTO, RequestType.ACCOUNT_OPENING);
		}
	}

	private CustomerProfile updateQcbStatusInProfile(CustomerProfile profile, ThirdPartyStatus qcbStatus) {

		Map<String, Object> updateParams = new HashMap<>();
		updateParams.put(CustomerProfileRepository.QCB_STATUS, qcbStatus.name());
		updateParams.put(CustomerProfileRepository.QCB_CHECK_DATE_TIME, DateUtility.getCurrentTimeStamp());
		return customerProfileRepository.update(updateParams, profile);

	}

	private void sendOrgCreationEmailSMS(Long requestId, String ticket, CustomerProfile profile) {

		String balanceLimit = null;
		// TODO
//				Optional
//				.ofNullable(kycLimitMasterService.getKycLimitMaster(KycType.FULL, profile.getUserType(),
//						profile.getUserSubType()))
//				.map(KycLimitMaster::getMaxWalletBalanceLimit).map(Object::toString).orElse("0");
		Map<String, Object> additionalFields = new HashMap<>();
		additionalFields.put("CR_NUMBER", profile.getCommercialRegistrationNumber());
		additionalFields.put("KYC_TYPE", KycType.FULL.name());
		additionalFields.put("TICKET_NUM", ticket);
		additionalFields.put("WALLET_LIMIT", balanceLimit);
		QueueDTO notificationDTO = QueueDTO.builder().customerId(profile.getCustomerId()).lang(profile.getAppLanguage())
				.requestId(requestId).additionalFields(additionalFields).build();
		producer.sendEmailAndSmsToTopic(notificationDTO);
	}

}
