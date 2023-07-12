package com.finnomo.mw.service;

import java.util.Date;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CBConstants;
import com.finnomo.mw.dto.XmlRequestDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.RegulatoryRequestType;
import com.finnomo.mw.enums.RequestType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.model.RegulatoryRequestSteps;
import com.finnomo.mw.repo.CountryNationalityA2A3ModelRepository;
import com.finnomo.mw.repo.RegulatoryRequestRepository;
import com.finnomo.mw.repo.RegulatoryRequestStepsRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.IdGeneration;
import com.finnomo.mw.util.QcbUtility;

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

	@Value("${qcb.msisdn.prefix}")
	private String qcbMsisdnPrefix;
	@Autowired
	RegistrationTicketService registrationTicketService;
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

			if (!(qcbRequest.getMWRegulatoryRequestStep() == null
					|| qcbRequest.getMWRegulatoryRequestStep().isEmpty())) {
				isRecordClosed = QcbUtility.isRecordClosed(qcbRequest.getMWRegulatoryRequestStep());
				isAccountClosed = QcbUtility.isAccountClosed(qcbRequest.getMWRegulatoryRequestStep());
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

}
