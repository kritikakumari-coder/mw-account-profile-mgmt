package com.finnomo.mw.service;

import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.MWAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.DelinkHistoryDTO;
import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.dto.NotificationWrapper;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.NotificationType;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.DelinkHistoryRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DelinkCustomerAccountServiceImpl implements DelinkCustomerAccountService {

	@Value("${mw.notification.base.url}")
	private String notificationURI;

	@Value("${core.profile.base.url}")
	private String profileURI;

	@Autowired
	private WebClient.Builder webClientBuilder;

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
	private UserService userService;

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

	@Override
	public ResponseDTO delinkCustomerAccount(HttpServletRequest request, DelinkRequestDTO delinkRequestDTO,
			String api) {
		Long requestId = null;
		ResponseDTO responseDTO = null;
		try {
			requestId = Utility.getRequestId(request);
			String locale = Utility.getLocale(Utility.getRequestLang(request)).toString();
			log.info(ApplicationConstants.LOG_PREFIX + ", delinkCustomerAccount For Mobile :{}", api, requestId, null,
					delinkRequestDTO.getMobile());

			Channel channel = Channel.getChannel(String.valueOf(request.getHeader(ApplicationConstants.CHANNEL)));
			if (!Channel.WEB.equals(channel))
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);

			CustomerProfile profile = customerProfileRepo.findByMobile(delinkRequestDTO.getMobile());
			if (profile == null)
				return responseDTO;

			log.info("RequestId:{} , Profile ID: {} ", requestId, profile.getCustomerId());

			if (delinkRequestDTO.getResidentId().equalsIgnoreCase(profile.getResidentId())) {
				return responseDTOBuilder.build(ResponseCodeConstant.PROFILE_ALREADY_EXISTS_DELINKED);
			}

			if (Boolean.TRUE.equals(moduleService.isModuleDisabled(api))) {
				log.info(ApplicationConstants.LOG_PREFIX + " , Module under maintainence", api, requestId, null);
				return responseDTOBuilder.build(ResponseCodeConstant.MODULE_DISABLED);
			}

			AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().build();
			agentLevelData = makerCheckerService.createMakerAgent(delinkRequestDTO, agentLevelData);

			responseDTO = userService.deregisterAtQcb(api, requestId, profile, ModuleName.DELINK_ACCOUNT);

			log.info(ApplicationConstants.LOG_PREFIX + " Qcb deregistering responseDto : {}", api, requestId,
					profile.getCustomerId(), responseDTO);

			responseDTO = processQcbDeRegistrationResponse(requestId, responseDTO, profile,
					delinkRequestDTO.getResidentId(), agentLevelData, locale);

			log.info(ApplicationConstants.LOG_PREFIX + " responseDto after processQcbDeRegistrationResponse : {}", api,
					requestId, profile.getCustomerId(), responseDTO);

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		} catch (Exception ex) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error delinkCustomerAccount : {}", api, requestId, null, ex);
			return responseDTOBuilder.build(ResponseCodeConstant.CUSTOMER_DELINK_FAILED);
		}
	}

	@Transactional
	private ResponseDTO processQcbDeRegistrationResponse(Long requestId, ResponseDTO responseDTO,
			CustomerProfile profile, String newResidentId, AgentLevelDataDTO agentLevelData, String locale) {
		ResponseDTO coreResponse = null;
		if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE) {
			DelinkHistoryDTO dlinkHistoryModel = DelinkHistoryDTO.builder().newMobile("D" + profile.getMobile())
					.oldMobile(profile.getMobile()).customerId(profile.getCustomerId())
					.oldResidentId(profile.getResidentId()).isClaimed(false).newResidentId(newResidentId)
					.agentLevelDataId(agentLevelData.getAgentLevelId()).build();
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

			userDetail.setMobile(dlinkHistoryModel.getNewMobile());
			coreResponse = webClientUtility.updateCore(CoreAPIConstants.CUSTOMER_PROFILE
					.concat(ApplicationConstants.Delimiters.FORWARD_SLASH).concat(profile.getCustomerId().toString()),
					updateParams);
			validateCoreDataSave(coreResponse);
			coreResponse = webClientUtility
					.updateCore(CoreAPIConstants.USER_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH)
							.concat(userDetail.getUserDetailId().toString()), updateParams);
			validateCoreDataSave(coreResponse);
			eventLockSevice.lockByEvent(requestId, profile.getCustomerId(), LockEventType.DELINKED);
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		} else if (responseDTO.getStatusCode() == ResponseCodeConstant.PENDING_CODE) {
			customerCommunications(requestId, responseDTO, profile, locale);
			return responseDTOBuilder.build(ResponseCodeConstant.PENDING_CUSTOMER_DELINK);
		} else {
			customerCommunications(requestId, responseDTO, profile, locale);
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

		log.info(ApplicationConstants.NOTIFICATION_WRAPPER_LOG_PREFIX, requestId, notifictionObj);
		webClientBuilder.build().post().uri(notificationURI.concat(ApplicationConstants.Delimiters.FORWARD_SLASH)
				.concat(MWAPIConstants.SEND_NOTIFICATION)).bodyValue(queueDTOReq);

	}

}
