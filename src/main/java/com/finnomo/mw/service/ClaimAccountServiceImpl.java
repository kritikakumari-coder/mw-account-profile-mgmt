package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentAccessRightsDTO;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.DelinkHistoryDTO;
import com.finnomo.mw.dto.QcbRequestDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.dto.TicketResponseDTO;
import com.finnomo.mw.dto.UserDetailDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.BOUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.grpc.config.ClaimAccountServiceGrpc.ClaimAccountServiceImplBase;
import com.finnomo.mw.grpc.config.ClaimAccountServiceOuterClass.ClaimAccountMessageResponse;
import com.finnomo.mw.grpc.config.ClaimAccountServiceOuterClass.ClaimAccountRequest;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.DelinkHistoryRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.CustomHttpServletRequest;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ClaimAccountServiceImpl extends ClaimAccountServiceImplBase implements ClaimAccountService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private MakerCheckerService makerCheckerService;
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	@Autowired
	KafkaTemplate<String, String> kafkaTemplate;
	@Value("${topic.trigger.qcb.check}")
	private String topicQcbCheck;
	@Value("${brand.name}")
	private String brandName;
	
	@Autowired
	private DelinkHistoryRepository delinkHistoryRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private CustomerProfileService customerProfileService;

	@Autowired
	private AgentAccessRightsRepository agentAccessRightsRepo;

	@Autowired
	private LockingService lockingService;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;
	@Autowired
	private Producer producer;
	@Autowired
	private Utility utility;
	

	@Override
	public ResponseDTO claimAccount(HttpServletRequest request, ClaimAccountDTO claimAccountDTO, String api) {

		log.info(ApplicationConstants.LOG_PREFIX + ", Inside claim account", api, null, null);
		String agentId = request.getHeader(ApplicationConstants.AGENT_ID);

		Long requestId = Utility.getRequestId(request);
		try {

			CustomerProfile profile = customerProfileRepository.findByMobile(claimAccountDTO.getMobile());

			claimAccountDTO.setUserType(Utility.getUserType(request));
			claimAccountDTO.setUserSubType(Utility.getUserSubType(request));
			ResponseDTO ticket = checkAgentRights(request, claimAccountDTO, agentId, profile);
			if (ticket != null) {
				return ticket;
			} else {
				return performAction(request, claimAccountDTO, agentId);

			}
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ",  Error while claiming account : {}", api, requestId, null,
					e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	@Override
	public void performGrpcAction(ClaimAccountRequest request,
			StreamObserver<ClaimAccountMessageResponse> responseObserver) {
		ClaimAccountDTO claimAccountDTO = ClaimAccountDTO.builder().mobile(request.getMobile())
				.updateMobileNo(request.getUpdateMobileNo()).approveReason(request.getApproveReason())
				.approveStatus(ApprovalStatus.valueOf(request.getApproveStatus()))
				.approveComment(request.getApproveComment())
				.requestType(BORequestType.valueOf(request.getRequestType()))
				.userType(UserType.valueOf(request.getUserType()))
				.userSubType(UserSubType.valueOf(request.getUserSubType())).rid(request.getRid())
				.ridType(ResidentIdType.valueOf(request.getRidType())).build();

		HttpServletRequest requestBody = new CustomHttpServletRequest();
		ResponseDTO responseDTO = performAction(requestBody, claimAccountDTO, APIConstants.CLAIM_ACCOUNT);

		ClaimAccountMessageResponse.Builder response = ClaimAccountMessageResponse.newBuilder();
		if (responseDTO != null) {
			log.info("Claim account action performed. Returning response from profile.");
			response.setMessageCode(responseDTO.getStatusCode());
			response.setMessage(responseDTO.getMessage());
			response.setStatus(responseDTO.getStatus());
		}
		responseObserver.onNext(response.build());
		responseObserver.onCompleted();
	}

	private ResponseDTO performAction(HttpServletRequest request, ClaimAccountDTO claimAccountDTO, String api) {
		Long requestId = Utility.getRequestId(request);
		try {
			ResponseDTO responseDTO = null;

			log.info(ApplicationConstants.LOG_PREFIX + ", Request DTO : {}", api, requestId, null, claimAccountDTO);

			if (!ValidatorUtility.isValidMsisdn(claimAccountDTO.getUpdateMobileNo()))
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_MSISDN_CODE);

			UserDetailDTO userDetail = userDetailRepository.findFirstByEmailIgnoreCaseOrMobileAndUserTypeAndUserSubType(
					claimAccountDTO.getUpdateMobileNo(), claimAccountDTO.getUpdateMobileNo(),
					claimAccountDTO.getUserType(), claimAccountDTO.getUserSubType());

			if (userDetail != null)
				return responseDTOBuilder.build(ResponseCodeConstant.MOBILE_LINKED_TO_OTHER_ACCOUNT);
			CustomerAuth auth = null;

			DelinkHistoryDTO delinkHistory = delinkHistoryRepository
					.findFirstByNewMobileOrderByIdDesc(claimAccountDTO.getMobile());
			if (delinkHistory == null)
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);

			responseDTO = customerProfileService.findFirstProfileByCustomerId(requestId, delinkHistory.getCustomerId());
			if (responseDTO.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE)
				return responseDTO;
			CustomerProfile profile = (CustomerProfile) responseDTO.getData();
			String oldMobile = profile.getMobile();
			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.PROFILE_INSTANCE, api, requestId,
					profile.getCustomerId());

			if (!profile.getResidentId().equalsIgnoreCase(claimAccountDTO.getRid()))
				return ResponseDTO.builder().statusCode(ResponseCodeConstant.INVALID_RID_CODE)
						.data(new Object[] { claimAccountDTO.getRid() }).build();

			UserDetail userDetailData = userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			auth = customerAuthRepository.findByUserDetailId(userDetailData.getUserDetailId());
			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.AUTH_INSTANCE, api, requestId,
					profile.getCustomerId(), auth);
			Map<String, Object> profileMap = new HashMap<>();
			profileMap.put(ApplicationConstants.MOBILE, claimAccountDTO.getUpdateMobileNo());
			lockingService.unlockByEvent(request, requestId, profile.getCustomerId(), LockEventType.DELINKED_UNLOCK, null, null);
			Map<String, Object> delinkMap = new HashMap<>();
			delinkMap.put(ApplicationConstants.NEW_MOBILE, claimAccountDTO.getUpdateMobileNo());
			delinkMap.put(ApplicationConstants.IS_CLAIMED, true);
			delinkHistoryRepository.update(delinkMap, delinkHistory);
			Map<String, Object> authMap = new HashMap<>();
			authMap.put(ApplicationConstants.IS_PASSWORD_TEMPORARY, true);
			Map<String, Object> userDetailMap = new HashMap<>();
			userDetailMap.put(ApplicationConstants.MOBILE, claimAccountDTO.getUpdateMobileNo());
			customerProfileRepository.update(profileMap, profile);
			customerAuthRepository.update(authMap, auth);
			userDetailRepository.update(userDetailMap, userDetailData);

			// prepare qcb request
			log.info(ApplicationConstants.LOG_PREFIX + ", Preparing qcb requet.", ActionType.REGISTRATION, requestId,
					profile.getCustomerId());
			QcbRequestDTO qcbRequestDTO = QcbRequestDTO.builder().channel(Channel.WEB)
					.customerId(profile.getCustomerId()).moduleName(ModuleName.CLAIM_ACCOUNT)
					.thirdPartyAction(ActionType.REGISTRATION).requestId(requestId).build();
			log.info(ApplicationConstants.LOG_PREFIX + ", pushing qcb request-{} into topic-{}",
					qcbRequestDTO.getThirdPartyAction(), qcbRequestDTO.getRequestId(), qcbRequestDTO.getCustomerId(),
					qcbRequestDTO, topicQcbCheck);

			Message<String> kafkaMessage = MessageBuilder
					.withPayload(objectMapper.writeValueAsString(qcbRequestDTO))
					.setHeader(KafkaHeaders.TOPIC, topicQcbCheck)
					.setHeader(ApplicationConstants.CORRELATION_ID,
							utility.getCorrelationIdForNextCall(ApplicationConstants.MW_ACCOUNT_PROFILE_MGMT))
					.build();
			kafkaTemplate.send(kafkaMessage);

			// send claim_account success notification
			SearchUserTicketDTO searchUserTicketDto = SearchUserTicketDTO.builder().customerId(profile.getCustomerId())
					.ticketCategory(ModuleName.CLAIM_ACCOUNT.toString()).ticketStatus(TicketStatus.CLOSED.name())
					.build();
			log.info("searchUserTicketDto for searchCriteria on searchTicket api is : {}", searchUserTicketDto);
			TicketDetailsModel ticketDetail = ticketDetailsRepository.searchExistingTicket(searchUserTicketDto);
			log.info("TicketDetail fetching response : {}", ticketDetail);
			
			if (ticketDetail != null) {
				log.info("Ticket exists with request : {}", searchUserTicketDto);
				sendClaimAccountSuccessNotification(qcbRequestDTO, ticketDetail, oldMobile, profile);
			}
			
			return responseDTOBuilder.build(ResponseCodeConstant.CLAIM_SUCCESS_CODE);

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ",  Error while performing action in claiming account : {}",
					api, requestId, null, e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO checkAgentRights(HttpServletRequest request, ClaimAccountDTO claimAccountData, String agentId,
			CustomerProfile profile) {
		try {
			log.info("Checking agent rights for agent id : {}", agentId);
			AgentAccessRightsDTO rights = agentAccessRightsRepo.findByUserIdAndModule(agentId,
					ApplicationConstants.CLAIM_ACCOUNT);
			ObjectMapper mapper = new ObjectMapper();

			String requestString;
			requestString = mapper.writeValueAsString(claimAccountData);

			TicketResponseDTO ticketResponse = null;
			if (rights != null) {
				if (rights.getMakerChecker().equalsIgnoreCase(ApplicationConstants.NO_MC)) {

					AgentLevelDataDTO agentLevelDataDTO = makerCheckerService.createAgentLevelData(claimAccountData,
							agentId, BOUserType.CHECKER);
					TicketDTO ticket = TicketDTO.builder().customerId(String.valueOf(profile.getCustomerId()))
							.comment(claimAccountData.getApproveComment()).language(Utility.getLanguage(request))
							.l1Status(claimAccountData.getApproveStatus().name())
							.l2Status(claimAccountData.getApproveStatus().name()).modifiedBy(agentId)
							.nationality(profile.getCustomerNationality())
							.reason(claimAccountData.getRequestType().toString())
							.requesterUserType(BOUserType.CHECKER.name())
							.requestDescription(claimAccountData.getApproveComment()).techUserId(agentId)
							.ticketCategory(BORequestType.CLAIM_ACCOUNT.name()).imageIds(claimAccountData.getImageIds())
							.requestSubject(ApplicationConstants.CUSTOMER_COUNT)
							.agentLevelDataId(String.valueOf(agentLevelDataDTO.getAgentLevelId())).build();
					log.info("Sending ticket request : {}", mapper.writeValueAsString(claimAccountData));
					ResponseDTO resp = webClient.saveTicket(CoreAPIConstants.SAVE_TICKET, ticket);
					if (resp.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
						return responseDTOBuilder.build(ResponseCodeConstant.ERROR_CREATION_AT_TICKETING_SYSTEM);
					}
					return null;
				} else {

					AgentLevelDataDTO agentLevelDataDTO = makerCheckerService.createAgentLevelData(claimAccountData,
							agentId, BOUserType.MAKER);
					TicketDTO ticket = TicketDTO.builder().customerId(String.valueOf(profile.getCustomerId()))
							.comment(claimAccountData.getApproveComment()).language(Utility.getLanguage(request))
							.l1Status(claimAccountData.getApproveStatus().name())
							.nationality(profile.getCustomerNationality())
							.reason(claimAccountData.getRequestType().toString())
							.requesterUserType(BOUserType.MAKER.name())
							.requestDescription(claimAccountData.getApproveComment())
							.ticketCategory(BORequestType.CLAIM_ACCOUNT.name()).ticketData(requestString)
							.requestSubject(ApplicationConstants.CUSTOMER_COUNT)
							.agentLevelDataId(String.valueOf(agentLevelDataDTO.getAgentLevelId())).build();
					log.info("Sending ticket request : {}", mapper.writeValueAsString(claimAccountData));
					ResponseDTO resp = webClient.saveTicket(CoreAPIConstants.SAVE_TICKET, ticket);
					if (resp.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
						return responseDTOBuilder.build(ResponseCodeConstant.ERROR_CREATION_AT_TICKETING_SYSTEM);
					} else {
						ticketResponse = webClient.getFirstInstance(resp, TicketResponseDTO.class);
					}
					return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE,
							new Object[] { String.valueOf(ticketResponse.getTicketId()) });
				}
			}

		} catch (Exception e) {
			log.error("Exception occurred: {}", e);
		}
		return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
	}
	
	private void sendClaimAccountSuccessNotification(QcbRequestDTO qcbRequestDTO, TicketDetailsModel ticketDetail,
			String oldMobile, CustomerProfile updatedProfile) {

		Map<String, Object> parameterMap = new HashMap<>();
		try {
			log.info("RequestId:{}, sendClaimAccountSuccessNotification For Claim Account started!",
					qcbRequestDTO.getRequestId());

			parameterMap.put(EngagementConstants.BRAND_NAME, brandName);
			parameterMap.put(EngagementConstants.OLD_MOBILE, oldMobile);
			parameterMap.put(EngagementConstants.TICKET_NUM, ticketDetail.getTicketId().toString());

			QueueDTO queueDTO = QueueDTO.builder().customerId(updatedProfile.getCustomerId())
					.lang(updatedProfile.getAppLanguage()).requestId(qcbRequestDTO.getRequestId())
					.notificationChannel(NotificationChannels.EMAIL).additionalFields(parameterMap).build();
			// send email
			queueDTO.setCodeConstant(EngagementConstants.CLAIM_ACCOUNT_SUCCESS_MESSAGE);
			producer.sendEmailAndSmsToTopic(queueDTO);

			log.info("RequestId:{}, sendClaimAccountSuccessNotification For Claim Account completed!",
					qcbRequestDTO.getRequestId());
		} catch (Exception e) {
			e.printStackTrace();
			log.info("error in sending notification for claim account, ERROR : {}", e.getMessage());
		}
	}

}
