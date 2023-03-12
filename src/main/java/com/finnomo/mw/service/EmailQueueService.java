package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.EmailNotificationWrapper;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.model.CustomerProfile;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailQueueService {

	@Autowired
	private Producer producer;
	
	private EmailQueueService() {

	}

	public void addNotificationRequest(EmailNotificationWrapper emailConfig, CustomerProfile customerProfile,
			String code, LanguagesEnum language, ClickAction action) {
		log.info("Adding email to queue");
		QueueDTO reqQueue = new QueueDTO();
		reqQueue.setCustomerId(customerProfile.getCustomerId());
		reqQueue.setLang(customerProfile.getAppLanguage());
		reqQueue.setActionType(action.name());
		reqQueue.setNotificationChannel(NotificationChannels.EMAIL);
		reqQueue.setLang(language.name());
		reqQueue.setCodeConstant(EngagementConstants.EMAIL_LINK_VERIFICATION_BODY);
		producer.sendMsgToTopic(reqQueue);
	}

}
