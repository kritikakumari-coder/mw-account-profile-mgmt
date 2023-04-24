package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.model.CustomerProfile;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationQueueService {

	@Autowired
	private Producer producer;

	public void addNotificationToQueue(Long requestId, CustomerProfile profile, Integer emailTokenValidity) {
		try {
			Map<String, Object> additionalData = new HashMap<>();
			additionalData.put(ApplicationConstants.UPDATE_PERIOD, emailTokenValidity);
			QueueDTO reqQueue = new QueueDTO();
			reqQueue.setCustomerId(profile.getCustomerId());
			reqQueue.setLang(profile.getAppLanguage());
			reqQueue.setActionType(ClickAction.EMAIL_VERIFY.name());
			reqQueue.setNotificationChannel(NotificationChannels.INAPP);
			reqQueue.setAdditionalFields(additionalData);
			reqQueue.setCodeConstant(EngagementConstants.NOTIFICATION_LINK_VERIFICATION_BODY);
			producer.sendMsgToTopic(reqQueue);

		} catch (Exception e) {
			log.info("RequestId:{}, unable to send notification for key:{} ;Error {} ",
					requestId, ClickAction.EMAIL_VERIFY, e.getMessage());
		}
	}

}
