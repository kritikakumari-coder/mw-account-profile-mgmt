package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CustomerPartyConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.RidDetailsDTO;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.SampleQIDDetails;
import com.finnomo.mw.model.ServiceResponseAndDataModel;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.SampleQIDDetailsRepository;
import com.finnomo.mw.util.IdGeneration;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MOIValidationServiceImpl implements MOIValidationService {

	@Autowired
	private QIDSoapService soapService;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	protected Producer producer;
	@Autowired
	protected SampleQIDDetailsRepository sampleQIDDetailsRepository;

	@Value("${is.soap.active}")
	private Boolean isSoapActive;

	@Override
	public ResponseDTO getQidDetailsFromSoapAPI(HttpServletRequest request, Long requestId, String qid,
			String apiName) {

		log.info("Inside getQidDetailsFromSoapAPI for request id : {} and QID number : {} with isSoapActive ; {}",
				requestId, qid, isSoapActive);

		RidDetailsDTO ridDetails = null;
		if (!isSoapActive.booleanValue()) {
			ridDetails = prepareSampleQidData(qid);
			if (ridDetails == null) {
				log.info("ridDetails is null for QID: {}", qid);
				throw new OnboardException(ResponseCodeConstant.SOAP_ERROR_CODE);
			}
		} else {
			ResponseEntity<Object> respEntity = soapService.getQidDetails(request, qid, ResidentIdType.QatarID);
			log.info(ApplicationConstants.LOG_PREFIX + "Response received {} . response Entity {}", apiName, requestId,
					null, respEntity.getBody(), respEntity);
			ServiceResponseAndDataModel responseBody = (ServiceResponseAndDataModel) respEntity.getBody();

			if (responseBody == null)
				return responseDTOBuilder.build(ResponseCodeConstant.SOAP_ERROR_CODE);

			Long customerId = Long.valueOf(Utility.getCustomerIdFromRequest(request));
			if (!CustomerPartyConstants.SUCCESS.equalsIgnoreCase(responseBody.getReasonCode())) {
				log.info(ApplicationConstants.LOG_PREFIX + " QID soap failed:{}", apiName, requestId, customerId,
						responseBody);
				Object[] arr = new Object[] { qid };
				Integer soapErrCode = getSoapErrorCodeMapping(responseBody.getReasonCode());
				if (customerId != null && ResponseCodeConstant.SOAP_ERR_ID_NOT_FOUND_CODE.equals(soapErrCode)) {
					log.info(ApplicationConstants.LOG_PREFIX + "SOAP error qid not correct,sending sms and email",
							apiName, requestId, customerId);
					CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId);
					sendRidValidationNotification(requestId, profile);
				}
				return responseDTOBuilder.build(soapErrCode, arr);
			}

			ridDetails = responseBody.getRidDetails();
			log.info(ApplicationConstants.LOG_PREFIX + "Soap response is success, Response:{}", apiName, requestId,
					customerId, ridDetails);
		}
		ridDetails.setIdentificationType(ResidentIdType.QID.toString());
		ridDetails.setTxnCode(IdGeneration.getTransactionCodeId());
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, ridDetails);
	}

	private void sendRidValidationNotification(Long requestId, CustomerProfile profile) {
		try {
			QueueDTO notificationDTO = QueueDTO.builder().customerId(profile.getCustomerId())
					.lang(profile.getAppLanguage()).requestId(requestId)
					.codeConstant(EngagementConstants.MOI_VALIDATION_FAIL_CODE).build();

			producer.sendEmailAndSmsToTopic(notificationDTO);

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Error while sending RidValidation notification : {} ",
					"RID_VALIDATION", requestId, null, e.getMessage());
		}
	}

	private RidDetailsDTO prepareSampleQidData(String qid) {

		SampleQIDDetails sampleQIDDetails = sampleQIDDetailsRepository.findByQid(qid);
		log.info("QID:{}, SAMPLE QID : {}", qid, sampleQIDDetails);
		if (sampleQIDDetails == null) {
			return null;
		}
		return RidDetailsDTO.builder().type(sampleQIDDetails.getType()).firstName(sampleQIDDetails.getFirstName())
				.familyName(sampleQIDDetails.getFamilyName()).sndName(sampleQIDDetails.getSecondName())
				.trdName(sampleQIDDetails.getThirdName()).frtName(sampleQIDDetails.getFourthName())
				.gender(sampleQIDDetails.getGender()).nationality(sampleQIDDetails.getNationality())
				.id(sampleQIDDetails.getQid()).birthDate(sampleQIDDetails.getDateOfBirth())
				.idExpiryDate(sampleQIDDetails.getExpiryDate()).build();
	}
}
