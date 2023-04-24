package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.AdditionalPayloadData;
import com.finnomo.mw.dto.NotificationBody;
import com.finnomo.mw.dto.NotificationData;
import com.finnomo.mw.dto.NotificationIdentifier;
import com.finnomo.mw.dto.NotificationRequest;
import com.finnomo.mw.dto.NotificationRequestBody;
import com.finnomo.mw.dto.NotificationRequestHeader;
import com.finnomo.mw.dto.NotificationWrapper;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.NotificationEngagementMaster;
import com.finnomo.mw.repo.NotificationEngagementMasterRepository;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationQueueService {

	@Value("${core.profile.url}")
	private String customerProfileUrl;

	@Value("${app.name}")
	private String appName;

	@Value("${authorization.key}")
	private String authorizationKey;

	@Value("${authorization.key.merchant}")
	private String authorizationKeyMerchant;

	@Value("${authorization.web.key}")
	private String authorizationWebKey;

	@Value("${brand.name}")
	String brandName;

	@Value("${call.center.help.details}")
	String customerCareHelp;

	@Value("${authorization.web.key.merchant}")
	private String authorizationWebKeyMerchant;

	@Autowired
	private WebClientUtility webClientUtility;

	@Autowired
	private Producer producer;

	@Autowired
	private NotificationEngagementMasterRepository notificationRepository;

	@Autowired
	private Utility utility;

	public void addNotificationToQueue(NotificationWrapper notificationWrapper, Integer emailTokenValidity) {
		try {
			String lang = Optional.ofNullable(notificationWrapper).map(NotificationWrapper::getLang).orElse("");
			log.info("RequestId:{}, Sending notification for key:{} , LANG : {}", notificationWrapper.getRequestId(),
					notificationWrapper.getKey(), lang);

			Map<String, String> customerIdMap = new HashMap<>();
			customerIdMap.put(String.valueOf(notificationWrapper.getCustomerProfile().getCustomerId()),
					notificationWrapper.getCustomerProfile().getMobile());

			NotificationEngagementMaster notificationMaster = notificationRepository
					.findFirstByClickAction(ClickAction.EMAIL_VERIFY);
			log.info("RequestId:{}, Key:{} , Notification Master:{}", notificationWrapper.getRequestId(),
					notificationWrapper.getKey(), notificationMaster);

			if (notificationMaster != null) {

				String txt = utility.replaceText(notificationMaster, notificationWrapper);

				/**
				 * fetching request
				 */
				log.info("notification text>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" + txt);
				NotificationRequest requestDTO = getNotification(notificationWrapper.getNotificationType(),
						ClickAction.EMAIL_VERIFY.toString(), notificationWrapper.getKey(), customerIdMap, txt,
						notificationWrapper.getLang());
				addNotificationRequest(requestDTO, lang, notificationWrapper.getCustomerProfile(), emailTokenValidity);
			} else {
				log.info("No notification data found for:{}", notificationWrapper.getKey());
			}

		} catch (Exception e) {
			log.info("RequestId:{}, unable to send notification for key:{} ;Error {} ",
					notificationWrapper.getRequestId(), notificationWrapper.getKey(), e.getMessage());
		}
	}

	public NotificationRequest getNotification(String notificationType, String txnType, String key,
			Map<String, String> customerIdMap, String message, String lang) {

		try {
			NotificationRequest notificationRequest = new NotificationRequest();
			notificationRequest.setAppName(appName);
			notificationRequest.setTxnType(txnType);
			notificationRequest.setNotificationType(notificationType);
			notificationRequest.setRequestBody(getNotificationBody(key, customerIdMap, message, lang));
			if (Boolean.TRUE.equals(isMerchantNotification(customerIdMap))) {
				notificationRequest.setRequestHeader(getNotificationHeaderMerchant());
			} else {
				notificationRequest.setRequestHeader(getNotificationHeader());
			}
			return notificationRequest;

		} catch (Exception e) {
			log.error("error while saving notification request : {} ", e.getMessage());
			return null;
		}
	}

	public NotificationRequestBody getNotificationBody(String key, Map<String, String> customerIdMap, String message,
			String lang) {
		try {
			NotificationRequestBody requestBody = new NotificationRequestBody();
			NotificationBody notificationBody = getNotificationData(key, message, lang);
			if (notificationBody == null)
				return null;

			requestBody.setNotification(notificationBody);
			requestBody.setNotificationIdentifierList(getNotificationIdentifier(customerIdMap));
			// set data same as notification
			requestBody.setData(getAdditionalNotificationData(notificationBody));
			// additional PayLaod
			AdditionalPayloadData additionalPayload = new AdditionalPayloadData();
			additionalPayload.setModuleId(key);
			requestBody.setAdditionalPayloadData(additionalPayload);

			return requestBody;

		} catch (Exception e) {
			log.error("error while saving notification request body: {} ", e.getMessage());
			return null;
		}
	}

	private NotificationBody getNotificationData(String key, String message, String lang) {

		try {
			NotificationEngagementMaster notificationMaster;
			notificationMaster = notificationRepository.findFirstByClickAction(ClickAction.EMAIL_VERIFY);
			if (notificationMaster == null)
				return null;

			NotificationBody notification = new NotificationBody();
			notification.setBody(message);
			notification.setMessage(message);
			notification.setClickAction(key);
			notification.setPushType(notificationMaster.getPushType());
			notification.setScheduleId(notification.getScheduleId());
			notification.setTargetAction(notificationMaster.getTargetAction());
			notification.setTargetActionData(notificationMaster.getTargetActionData());
			notification.setTitle(notificationMaster.getTitle());

			return notification;
		} catch (Exception e) {
			log.error("error while saving getNotificationData: {} ", e.getMessage());
			return null;
		}
	}

	private NotificationData getAdditionalNotificationData(NotificationBody notification) {

		try {
			NotificationData notificationData = new NotificationData();
			notificationData.setBigPictureUrl(notification.getBigPictureUrl());
			notificationData.setBody(notification.getBody());
			notificationData.setCampaignId(notification.getCampaignId());
			notificationData.setClickAction(notification.getClickAction());
			notificationData.setIcon(notification.getIcon());
			notificationData.setLargeIconUrl(notification.getLargeIconUrl());
			notificationData.setMessage(notification.getMessage());
			notificationData.setPushType(notification.getPushType());
			notificationData.setScheduleId(notification.getScheduleId());
			notificationData.setSound(notification.getSound());
			notificationData.setTargetAction(notification.getTargetAction());
			notificationData.setTitle(notification.getTitle());

			return notificationData;
		} catch (Exception e) {
			log.error("error while saving getNotificationData: {} ", e.getMessage());
			return null;
		}

	}

	private List<NotificationIdentifier> getNotificationIdentifier(Map<String, String> customerIdMap) {
		try {
			List<NotificationIdentifier> notificationIdentifierLst = new ArrayList<>();

			for (Entry<String, String> entry : customerIdMap.entrySet()) {
				NotificationIdentifier notificationIdentifier = new NotificationIdentifier();
				notificationIdentifier.setCustomerId(Long.valueOf(entry.getKey()));
				notificationIdentifier.setMobile(entry.getValue());
				notificationIdentifierLst.add(notificationIdentifier);
			}
			return notificationIdentifierLst;

		} catch (Exception e) {
			log.error("error while saving getNotificationIdentifier: {} ", e.getMessage());
			return Collections.emptyList();
		}
	}

	private NotificationRequestHeader getNotificationHeaderMerchant() {
		try {
			NotificationRequestHeader requestHeader = new NotificationRequestHeader();
			requestHeader.setAuthorizationKey(authorizationKeyMerchant);
			requestHeader.setAuthorizationWebKey(authorizationWebKeyMerchant);
			requestHeader.setContentType(MediaType.APPLICATION_JSON.toString());
			return requestHeader;

		} catch (Exception e) {
			log.error("error while saving notification request header: {} ", e.getMessage());
			return null;
		}
	}

	public NotificationRequestHeader getNotificationHeader() {
		try {
			NotificationRequestHeader requestHeader = new NotificationRequestHeader();
			requestHeader.setAuthorizationKey(authorizationKey);
			requestHeader.setAuthorizationWebKey(authorizationWebKey);
			requestHeader.setContentType(MediaType.APPLICATION_JSON.toString());
			return requestHeader;

		} catch (Exception e) {
			log.error("error while saving notification request header: {} ", e.getMessage());
			return null;
		}
	}

	public void addNotificationRequest(NotificationRequest notificationDTO, String lang,
			CustomerProfile profile, Integer emailTokenValidity) {
		Map<String, Object> additionalData = new HashMap<>();
		additionalData.put(ApplicationConstants.UPDATE_PERIOD, emailTokenValidity);
		QueueDTO reqQueue = new QueueDTO();
		reqQueue.setCustomerId(profile.getCustomerId());
		reqQueue.setLang(profile.getAppLanguage());
		reqQueue.setActionType(ClickAction.EMAIL_VERIFY.name());
		reqQueue.setNotificationChannel(NotificationChannels.INAPP);
		reqQueue.setAdditionalFields(additionalData);
		reqQueue.setLang(lang);
		reqQueue.setCodeConstant(EngagementConstants.NOTIFICATION_LINK_VERIFICATION_BODY);
		producer.sendMsgToTopic(reqQueue);
	}

	private Boolean isMerchantNotification(Map<String, String> customerIdMap) {
		log.info("Merchant Notification>>>>{}", customerIdMap);
		CustomerProfile profile = null;
		for (Entry<String, String> entry : customerIdMap.entrySet()) {
			if (entry.getKey() != null) {
				profile = webClientUtility.findByUserId(Long.valueOf(entry.getKey()),
						customerProfileUrl.concat(ApplicationConstants.CORE_PROFILE_CUSTOMER));
				if (profile != null) {
					break;
				}
			}
		}
		return (profile != null && UserType.ORGANIZATION.equals(profile.getUserType()));
	}

}
