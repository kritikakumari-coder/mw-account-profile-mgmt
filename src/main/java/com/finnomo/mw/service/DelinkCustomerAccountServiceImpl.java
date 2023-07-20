package com.finnomo.mw.service;

import java.sql.Date;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentAccessRightsDTO;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.DelinkHistoryDTO;
import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.dto.NotificationWrapper;
import com.finnomo.mw.dto.QcbRequestDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.dto.TicketResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.BOUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.NotificationType;
import com.finnomo.mw.grpc.config.DelinkAccountServiceGrpc.DelinkAccountServiceImplBase;
import com.finnomo.mw.grpc.config.DelinkAccountServiceOuterClass.DelinkMessageResponse;
import com.finnomo.mw.grpc.config.DelinkAccountServiceOuterClass.DelinkRequest;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.DelinkHistoryRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.CustomHttpServletRequest;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DelinkCustomerAccountServiceImpl extends DelinkAccountServiceImplBase
		implements DelinkCustomerAccountService {

	@Value("${core.profile.url}")
	private String profileURI;

	@Autowired
	private WebClientUtility webClientUtility;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private CustomerProfileRepository customerProfileRepo;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private CustomerAuthRepository customerAuthRepository;

	@Autowired
	private MakerCheckerService makerCheckerService;

	@Autowired
	private ModuleService moduleService;

	@Autowired
	private UserBasedMessageService userBasedMessageService;

	@Autowired
	private EngagementMasterService engagementMasterService;

	@Autowired
	private EventLockService eventLockSevice;

	@Autowired
	private DelinkHistoryRepository delinkHistoryRepository;
	@Autowired
	private AgentAccessRightsRepository agentAccessRightsRepo;
	@Autowired
	private Producer producer;
	@Value("${qcb.deregister.url}")
	private String qcbDeregisterURL;

	@Override
	public ResponseDTO delinkCustomerAccount(HttpServletRequest request, DelinkRequestDTO delinkRequestDTO,
			String api) {
		Long requestId = null;

		try {

			CustomerProfile profile = customerProfileRepo.findByMobile(delinkRequestDTO.getMobile());
			if (profile == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_CUSTOMER_FOUND_CODE);
			ResponseDTO ticket = checkAgentRights(request, delinkRequestDTO, profile);
			if (ticket != null) {
				return ticket;
			} else {
				return performAction(request, delinkRequestDTO, api);

			}
		} catch (Exception ex) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error delinkCustomerAccount : {}", api, requestId, null, ex);
			return responseDTOBuilder.build(ResponseCodeConstant.CUSTOMER_DELINK_FAILED);
		}
	}

	@Override
	public void performAction(DelinkRequest request, StreamObserver<DelinkMessageResponse> responseObserver) {
		try {
			log.info("Delink service got grpc call for agent level data id : {}", request.getAgentLevelDataId());
			DelinkRequestDTO delinkRequestDTO = DelinkRequestDTO.builder()
					.agentLevelDataId(request.getAgentLevelDataId()).residentId(request.getResidentId())
					.mobile(request.getMobile()).approveReason(request.getApproveReason())
					.approveComment(request.getApproveComment())
					.approveStatus(ApprovalStatus.valueOf(request.getApproveStatus().toUpperCase()))
					.channel(Channel.WEB).build();
			HttpServletRequest req = new CustomHttpServletRequest();
			ResponseDTO responseDTO = performAction(req, delinkRequestDTO, APIConstants.DELINK_CUSTOMER_ACCOUNT);
			DelinkMessageResponse.Builder response = DelinkMessageResponse.newBuilder();
			if (responseDTO != null) {
				response.setMessageCode(responseDTO.getStatusCode());
				response.setMessage(responseDTO.getMessage());
				response.setStatus(responseDTO.getStatus());
			}
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error(profileURI);
		}
	}

	private ResponseDTO performAction(HttpServletRequest request, DelinkRequestDTO delinkRequestDTO, String api) {

		ResponseDTO responseDTO = null;
		Long requestId = Utility.getRequestId(request);
		String locale = Utility.getLocale(Utility.getRequestLang(request)).toString();
		log.info(ApplicationConstants.LOG_PREFIX + ", delinkCustomerAccount For Mobile :{}", api, requestId, null,
				delinkRequestDTO.getMobile());
		try {
			Channel channel = null;
			if (delinkRequestDTO.getChannel() != null)
				channel = delinkRequestDTO.getChannel();
			else
				channel = Channel.getChannel(String.valueOf(request.getHeader(ApplicationConstants.CHANNEL)));
			if (!Channel.WEB.equals(channel))
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
			CustomerProfile profile = customerProfileRepo.findByMobile(delinkRequestDTO.getMobile());
			if (profile == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_CUSTOMER_FOUND_CODE);

			log.info("RequestId:{} , Profile ID: {} ", requestId, profile.getCustomerId());

			if (delinkRequestDTO.getResidentId().equalsIgnoreCase(profile.getResidentId())) {
				return responseDTOBuilder.build(ResponseCodeConstant.PROFILE_ALREADY_EXISTS_DELINKED);
			}

			if (Boolean.TRUE.equals(moduleService.isModuleDisabled(api))) {
				log.info(ApplicationConstants.LOG_PREFIX + " , Module under maintainence", api, requestId, null);
				return responseDTOBuilder.build(ResponseCodeConstant.MODULE_DISABLED);
			}
			
			QcbRequestDTO qcbRequestDTO = QcbRequestDTO.builder().channel(Utility.getChannel(request))
					.moduleName(ModuleName.DELINK_ACCOUNT).thirdPartyAction(ActionType.DE_REGISTRATION)
					.requestId(Utility.getRequestId(request)).customerId(profile.getCustomerId()).build();
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			HttpEntity<Object> entity = new HttpEntity<>(qcbRequestDTO, headers);
			log.info("RequestId:{}, hitting Registration's DEREGISTER with request : {}", qcbRequestDTO.getRequestId(),
					qcbRequestDTO);
			ResponseEntity<ResponseDTO> qcbResponseEntity = restTemplate.postForEntity(qcbDeregisterURL, entity,
					ResponseDTO.class);
			responseDTO = qcbResponseEntity.getBody();
			log.info("RequestId:{}, qcb response from Registration's Delink : {}", qcbRequestDTO.getRequestId(),
					responseDTO);

			log.info(ApplicationConstants.LOG_PREFIX + " Qcb deregistering responseDto : {}", api, requestId,
					profile.getCustomerId(), responseDTO);

			responseDTO = processQcbDeRegistrationResponse(requestId, responseDTO, profile,
					delinkRequestDTO.getResidentId(), delinkRequestDTO.getAgentLevelDataId(), locale);

			log.info(ApplicationConstants.LOG_PREFIX + " responseDto after processQcbDeRegistrationResponse : {}", api,
					requestId, profile.getCustomerId(), responseDTO);

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);

		} catch (Exception ex) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error while performing action in delinkCustomerAccount : {}",
					api, requestId, null, ex);
			return responseDTOBuilder.build(ResponseCodeConstant.CUSTOMER_DELINK_FAILED);
		}

	}

	@Transactional
	private ResponseDTO processQcbDeRegistrationResponse(Long requestId, ResponseDTO responseDTO,
			CustomerProfile profile, String newResidentId, Long agentLevelDataId, String locale) {
		ResponseDTO coreResponse = null;
		if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE) {
			DelinkHistoryDTO dlinkHistoryModel = DelinkHistoryDTO.builder().newMobile("D" + profile.getMobile())
					.oldMobile(profile.getMobile()).customerId(profile.getCustomerId())
					.oldResidentId(profile.getResidentId()).isClaimed(false).newResidentId(newResidentId)
					.agentLevelDataId(agentLevelDataId).build();
			coreResponse = delinkHistoryRepository.save(dlinkHistoryModel);
			if (coreResponse == null || coreResponse.getStatusCode() != ResponseCodeConstant.DELINK_CODE) {
				log.error("Failed to create delink entry at core microservice.");
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			}
			profile.setMobile(dlinkHistoryModel.getNewMobile());
			UserDetail userDetail = userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			if (userDetail == null) {
				log.info(LoggerConstants.USER_DETAILS_DOES_NOT_EXIST, profile.getCustomerId());
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			CustomerAuth customerAuth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			if (customerAuth == null) {
				log.info("Customer Id {} , Customer auth details does not exist", profile.getCustomerId());
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			Map<String, Object> updateParams = new HashMap<>();
			updateParams.put(ApplicationConstants.MOBILE, dlinkHistoryModel.getNewMobile());
			updateParams.put("isEnabled", false);
			userDetail.setMobile(dlinkHistoryModel.getNewMobile());
			coreResponse = webClientUtility.updateCore(
					CoreAPIConstants.CUSTOMER_PROFILE.concat(profile.getCustomerProfileId().toString()), updateParams);
			validateCoreDataSave(coreResponse);
			coreResponse = webClientUtility.updateCore(
					CoreAPIConstants.USER_DETAIL.concat(userDetail.getUserDetailId().toString()), updateParams);
			validateCoreDataSave(coreResponse);
			log.info("Updating customer auth for auth id :{}", customerAuth.getCustomerAuthId());
			updateParams.remove(ApplicationConstants.MOBILE);
			customerAuthRepository.update(updateParams, customerAuth);
			log.info("Auth table successfully updated for customer id : {}", profile.getCustomerId());
			eventLockSevice.lockByEvent(requestId, profile.getCustomerId(), LockEventType.DELINKED);
			customerCommunications(requestId, responseDTO, profile, locale);
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		} else if (responseDTO.getStatusCode() == ResponseCodeConstant.PENDING_CODE) {
			customerCommunications(requestId, responseDTO, profile, locale);
			return responseDTOBuilder.build(ResponseCodeConstant.PENDING_CUSTOMER_DELINK);
		} else {
			return responseDTOBuilder.build(ResponseCodeConstant.CUSTOMER_DELINK_FAILED);
		}
	}

	private Boolean validateCoreDataSave(ResponseDTO response) {
		if (response == null || response.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.error("Failed to update pustomer profile at core microservice.");
			return false;
		}
		return true;
	}

	private void customerCommunications(Long requestId, ResponseDTO responseDTO, CustomerProfile profile,
			String locale) {
		Map<String, String> map = new HashMap<>();
		map.put(EngagementConstants.CUST_NAME, profile.getFirstName());
		map.put(EngagementConstants.MOBILE, profile.getMobile());
		map.put(EngagementConstants.BRAND_NAME,
				userBasedMessageService.getLocalizedMsg(ResponseCodeConstant.BRAND_NAME));
		map.put(EngagementConstants.DATE_TIME,
				DateUtility.getDateTimeFromPattern(new Date(System.currentTimeMillis()), "dd MMMM yy hh:mm:ss aa"));
		if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE) {
			engagementMasterService.sendEmailSmsAsync(requestId, LanguagesEnum.valueOf(locale),
					EngagementConstants.SUCCESS_CUSTOMER_DELINK, profile, map, ClickAction.DELINK_ACCOUNT);
		} else {
			engagementMasterService.sendEmailSmsAsync(requestId, LanguagesEnum.valueOf(locale),
					EngagementConstants.FAILED_CUSTOMER_DELINK, profile, map, ClickAction.DELINK_ACCOUNT);
		}

		NotificationWrapper notifictionObj = NotificationWrapper.builder().customerProfile(profile)
				.key(ClickAction.DELINK_ACCOUNT.toString()).notificationType(NotificationType.INAPP.toString())
				.lang(locale).build();
		String lang = Optional.ofNullable(notifictionObj).map(NotificationWrapper::getLang).orElse("");
		QueueDTO queueDTOReq = new QueueDTO();
		queueDTOReq.setCustomerId(profile.getCustomerId());
		queueDTOReq.setLang(profile.getAppLanguage());
		queueDTOReq.setActionType(ClickAction.DELINK_ACCOUNT.name());
		queueDTOReq.setNotificationChannel(NotificationChannels.INAPP);
		queueDTOReq.setLang(lang);
		queueDTOReq.setCodeConstant(EngagementConstants.NOTIFICATION_LINK_VERIFICATION_BODY);
		producer.sendMsgToTopic(queueDTOReq);
		log.info(ApplicationConstants.NOTIFICATION_WRAPPER_LOG_PREFIX, requestId, notifictionObj);
	}

	private ResponseDTO checkAgentRights(HttpServletRequest request, DelinkRequestDTO delinkRequestDTO,
			CustomerProfile profile) {
		try {
			String agentId = request.getHeader(ApplicationConstants.AGENT_ID);
			AgentAccessRightsDTO rights = agentAccessRightsRepo.findByUserIdAndModule(agentId,
					ApplicationConstants.DELINK_ACCOUNT);
			ObjectMapper mapper = new ObjectMapper();

			String requestString;

			requestString = mapper.writeValueAsString(delinkRequestDTO);

			TicketResponseDTO ticketResponse = null;
			if (rights != null) {
				String reason= getRequestDescriptionForDelink(profile);
				if (rights.getMakerChecker().equalsIgnoreCase(ApplicationConstants.NO_MC)) {
					AgentLevelDataDTO agentLevelDataDTO = makerCheckerService.createAgentLevelData(delinkRequestDTO,
							agentId, BOUserType.CHECKER, reason);
					TicketDTO ticket = TicketDTO.builder().customerId(String.valueOf(profile.getCustomerId()))
							.comment(delinkRequestDTO.getApproveComment()).language(Utility.getLanguage(request))
							.l1Status(delinkRequestDTO.getApproveStatus().name())
							.l2Status(delinkRequestDTO.getApproveStatus().name())
							.nationality(profile.getCustomerNationality())
							.reason(getRequestDescriptionForDelink(profile))
							.requesterUserType(BOUserType.CHECKER.name())
							.requestDescription(reason)
							.ticketCategory(BORequestType.DELINK_ACCOUNT.name()).ticketData(requestString)
							.requestSubject(ApplicationConstants.CUSTOMER_COUNT)
							.agentLevelDataId(agentLevelDataDTO.getAgentLevelId().toString()).build();
					log.info("Ticket request : {}", mapper.writeValueAsString(ticket));
					ResponseDTO resp = webClientUtility.saveTicket(CoreAPIConstants.SAVE_TICKET, ticket);
					if (resp.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
						return responseDTOBuilder.build(ResponseCodeConstant.ERROR_CREATION_AT_TICKETING_SYSTEM);
					}
					return null;
				} else {
					AgentLevelDataDTO agentLevelDataDTO = makerCheckerService.createAgentLevelData(delinkRequestDTO,
							agentId, BOUserType.MAKER, reason);
					TicketDTO ticket = TicketDTO.builder().customerId(String.valueOf(profile.getCustomerId()))
							.comment(delinkRequestDTO.getApproveComment()).language(Utility.getLanguage(request))
							.l1Status(delinkRequestDTO.getApproveStatus().name())
							.nationality(profile.getCustomerNationality())
							.reason(delinkRequestDTO.getRequestType().toString())
							.requesterUserType(BOUserType.MAKER.name())
							.requestDescription(reason)
							.ticketCategory(BORequestType.DELINK_ACCOUNT.name()).ticketData(requestString)
							.requestSubject(ApplicationConstants.CUSTOMER_COUNT)
							.agentLevelDataId(agentLevelDataDTO.getAgentLevelId().toString()).build();

					log.info("Ticket request : {}", mapper.writeValueAsString(ticket));
					ResponseDTO resp = webClientUtility.saveTicket(CoreAPIConstants.SAVE_TICKET, ticket);
					if (resp.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
						return responseDTOBuilder.build(ResponseCodeConstant.ERROR_CREATION_AT_TICKETING_SYSTEM);
					} else {
						ticketResponse = webClientUtility.getFirstInstance(resp, TicketResponseDTO.class);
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

	private String getRequestDescriptionForDelink(CustomerProfile profile) {
		return String.format(ApplicationConstants.DELINK_ACTION_TYPE, profile.getResidentIdType(), profile.getMobile(),
				profile.getResidentId());
	}

}
