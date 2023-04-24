package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.DelinkQuestionDTO;
import com.finnomo.mw.dto.MsisdnDetailsDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SubmitAnswerDTO;
import com.finnomo.mw.dto.SubmitAnswersDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.DelinkAnswer;
import com.finnomo.mw.model.DelinkQuestionMaster;
//import com.finnomo.mw.model.TransactionHistory;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.AnswerDetailsRepository;
import com.finnomo.mw.repo.QuestionDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class QuestionServiceImpl implements QuestionService {
	@Autowired
	private AddressRepository addressRepository;
	@Autowired
	private AddressService addressService;
	@Autowired
	private CustomerProfileService customerProfileService;
	@Autowired
	private QuestionDetailsRepository questionDetailsRepository;
	@Autowired
	private AnswerDetailsRepository answerDetailsRepository;
	@Autowired
	private AgentLevelDataRepository agentLevelDataRepository;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private AgentDetailRepository agentDetailRepository;

	private static final Boolean ANSWER_REQUIRED = true;
	private static final String NA = "NA";
	private static final Integer MIN_CORRECT_ANSWER_REQUIRED = 3;

	@Override
	public ResponseEntity<Object> fetchQuestions(HttpServletRequest request, MsisdnDetailsDTO msisdnDetailsDTO,
			String api) {
		try {
			Long requestId = Utility.getRequestId(request);
			log.info(ApplicationConstants.LOG_PREFIX + " , fetching questions ", api, requestId, null);

			List<DelinkQuestionMaster> questions = questionDetailsRepository.findAllByIsEnabled(true);

			if (questions == null || questions.isEmpty()) {
				log.info(ApplicationConstants.LOG_PREFIX + ", no question found", api, requestId, null);
				return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE),
						HttpStatus.OK);
			}

			CustomerProfile profile = null;
			if (Boolean.TRUE.equals(ANSWER_REQUIRED) && msisdnDetailsDTO.getTxnCode() != null
					&& !msisdnDetailsDTO.getTxnCode().isEmpty()) {

				ResponseDTO responseDTO = customerProfileService.findFirstProfileByMobile(requestId,
						msisdnDetailsDTO.getTxnCode());
				if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE)
					profile = (CustomerProfile) responseDTO.getData();
			}

			List<DelinkQuestionDTO> questionsDTO = new ArrayList<>();
			for (DelinkQuestionMaster question : questions) {
				questionsDTO.add(DelinkQuestionDTO.builder().id(question.getId()).question(question.getQuestion())
						.description(question.getDescription()).inputType(question.getInputType().name())
						.answer(updateAnswer(requestId, api, question, profile))
						.inputConstraintRequired((question.getInputConstraint() != null))
						.inputConstraint(question.getInputConstraint()).build());
			}

			log.info(ApplicationConstants.LOG_PREFIX + ", questions Size : {}", api, requestId, null,
					questionsDTO.size());
			return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, questionsDTO),
					HttpStatus.OK);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + LoggerConstants.ERROR_OCCURED, api, null, null, e.getMessage());
			return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE),
					HttpStatus.EXPECTATION_FAILED);
		}
	}

	private String updateAnswer(Long requestId, String api, DelinkQuestionMaster questionDetailsModel,
			CustomerProfile profile) {
		try {
			if (profile == null || questionDetailsModel.getValidationType() == null)
				return NA;
			else if (questionDetailsModel.getValidationType()
					.equals(DelinkQuestionMaster.ValidationType.REGISTERED_EMAIL)) {
				return profile.getEmail() == null ? NA : profile.getEmail();
			} else if (questionDetailsModel.getValidationType().equals(DelinkQuestionMaster.ValidationType.PIN_CODE)) {
				AddressDTO address = addressRepository.findFirstByCustomerIdAndAddressType(profile.getCustomerId(),
						AddressTypeEnum.PRIMARY);
				return getPinCode(address);
			}
//			else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_ADDMONEY_AMOUNT)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId(), TransactionType.ADD_MONEY);
//				return getTransactionAmount(transactionHistory);
//			} else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_TRANSACTION_TYPE)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId());
//				return transactionHistory == null ? NA : transactionHistory.getTransactionType().name();
//			} else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_TRANSACTION_DATE)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId());
//				return transactionHistory == null ? NA
//						: DateUtility.getTimefromTimestamp(transactionHistory.getTransactionDateTime(),
//								DateUtility.DD_MM_YYYY);
//			}

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ", updateAnswer error occured: {}", api, requestId,
					profile.getCustomerId(), e.getMessage());

		}
		return NA;
	}

	private String getPinCode(AddressDTO address) {
		return address == null ? NA : address.getPinCode();
	}

//	private String getTransactionAmount(TransactionHistory transactionHistory) {
//		return transactionHistory == null ? NA : String.valueOf(transactionHistory.getTransactionAmount());
//	}

	@Override
	public ResponseEntity<Object> submitAnswers(HttpServletRequest request, SubmitAnswersDTO submitAnswersDTO,
			String api) {
		ResponseDTO responseDTO = null;
		try {
			Long requestId = Utility.getRequestId(request);
			Integer rightAnswer = 0;
			log.info(ApplicationConstants.LOG_PREFIX + " , submitting answers ", api, requestId, null);

			responseDTO = customerProfileService.findFirstProfileByMobile(requestId, submitAnswersDTO.getMobile());
			if (responseDTO.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE)
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);

			CustomerProfile profile = (CustomerProfile) responseDTO.getData();
			log.info("RequestId:{} , Profile ID: {} ", requestId, profile.getCustomerId());

			AgentLevelDataDTO agentLevelData = createMakerAgent(request, submitAnswersDTO, profile);
			log.info("Maker created RequestId:{} , agentLevelData ID: {} ", requestId,
					agentLevelData.getAgentLevelId());

			for (SubmitAnswerDTO submitAnswerDTO : submitAnswersDTO.getAnswers()) {
				if (Boolean.FALSE.equals(ANSWER_REQUIRED)) {
					responseDTO = validateQuestion(requestId, submitAnswerDTO, profile);
					if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE)
						rightAnswer++;
				} else {
					rightAnswer++;
				}

				DelinkAnswer answerDetailsModel = DelinkAnswer.builder()
						.agentLevelDataId(agentLevelData.getAgentLevelId()).questionId(submitAnswerDTO.getQuestionId())
						.answer(submitAnswerDTO.getAnswer()).customerId(profile.getCustomerId()).build();

				answerDetailsRepository.saveAndFlush(answerDetailsModel);

				log.info("Answer saved RequestId:{}, customer id:{}, question id:{}", requestId,
						profile.getCustomerId(), submitAnswerDTO.getQuestionId());

			}

			if (rightAnswer < MIN_CORRECT_ANSWER_REQUIRED)
				return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.LESS_CORRECT_ANSWERS),
						HttpStatus.OK);

			return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE), HttpStatus.OK);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + LoggerConstants.ERROR_OCCURED, api, null, null, e.getMessage());
			return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE),
					HttpStatus.EXPECTATION_FAILED);
		}
	}

	private ResponseDTO validateQuestion(Long requestId, SubmitAnswerDTO submitAnswerDTO, CustomerProfile profile) {
		try {
			DelinkQuestionMaster questionDetailsModel = questionDetailsRepository
					.findById(submitAnswerDTO.getQuestionId()).orElse(null);
			if (isEnabled(questionDetailsModel))
				return ResponseDTO.builder().statusCode(ResponseCodeConstant.FAILURE_CODE).build();
			else if (questionDetailsModel.getValidationType() == null)
				return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
			else if (validateValidationTypeAndEmail(submitAnswerDTO, profile, questionDetailsModel))
				return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
			else if (questionDetailsModel.getValidationType().equals(DelinkQuestionMaster.ValidationType.PIN_CODE))
				return addressService.validateCustomerPinCode(requestId, profile.getCustomerId(),
						submitAnswerDTO.getAnswer());
//			else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_ADDMONEY_AMOUNT)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId(), TransactionType.ADD_MONEY);
//				if (validateTransactionAmount(submitAnswerDTO, transactionHistory)) {
//					return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
//				}
//			} else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_TRANSACTION_TYPE)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId());
//				if (validateTransactionType(submitAnswerDTO, transactionHistory)) {
//					return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
//				}
//			} else if (questionDetailsModel.getValidationType()
//					.equals(QuestionDetailsModel.ValidationType.LAST_TRANSACTION_DATE)) {
//				TransactionHistory transactionHistory = transactionHistoryService
//						.fetchLastTransactionHistory(profile.getCustomerId());
//				if (transactionHistory != null && DateUtility
//						.getTimefromTimestamp(transactionHistory.getTransactionDateTime(), DateUtility.DD_MM_YYYY)
//						.equals(submitAnswerDTO.getAnswer())) {
//					return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
//				}
//			}

			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		} catch (Exception e) {
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
	}

	private boolean validateValidationTypeAndEmail(SubmitAnswerDTO submitAnswerDTO, CustomerProfile profile,
			DelinkQuestionMaster questionDetailsModel) {
		return questionDetailsModel.getValidationType().equals(DelinkQuestionMaster.ValidationType.REGISTERED_EMAIL)
				&& profile.getEmail().equalsIgnoreCase(submitAnswerDTO.getAnswer());
	}

	private boolean isEnabled(DelinkQuestionMaster questionDetailsModel) {
		return questionDetailsModel == null || Boolean.FALSE.equals(questionDetailsModel.getIsEnabled());
	}

//	private boolean validateTransactionType(SubmitAnswerDTO submitAnswerDTO, TransactionHistory transactionHistory) {
//		return transactionHistory != null
//				&& transactionHistory.getTransactionType().name().equals(submitAnswerDTO.getAnswer());
//	}
//
//	private boolean validateTransactionAmount(SubmitAnswerDTO submitAnswerDTO, TransactionHistory transactionHistory) {
//		return transactionHistory != null
//				&& transactionHistory.getTransactionAmount().equals(Double.valueOf(submitAnswerDTO.getAnswer()));
//	}

	private AgentLevelDataDTO createMakerAgent(HttpServletRequest request, SubmitAnswersDTO submitAnswersDTO,
			CustomerProfile profile) {
		String agentId = request.getHeader(ApplicationConstants.AGENT_ID);
		AgentDetail agentDetail = agentDetailRepository.findByAgentId(Long.valueOf(agentId));

		AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder()
				.creationDateTime(new Timestamp(System.currentTimeMillis())).module(BORequestType.QUESTION_ANSWER)
				.l1AgentId(agentId).l1AgentName(agentDetail.getAgentName())
				.l1ApproveComment(submitAnswersDTO.getApproveComment())
				.l1ApproveDateTime(new Timestamp(System.currentTimeMillis()))
				.l1ApproveReason(submitAnswersDTO.getApproveReason())
				.l1ApproveStatus(submitAnswersDTO.getApproveStatus().toString()).customerId(profile.getCustomerId())
				.recordId(profile.getCustomerProfileId().toString()).build();

		return agentLevelDataRepository.save(agentLevelData);

	}

}
