package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.model.CustomerProfile;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SmsQueueService {

	@Autowired
	Producer producer;

	public void addNotificationRequest(CustomerProfile customerProfile,
			String code, LanguagesEnum language, ClickAction action) {
		log.info("Putting SMS in queue");
		QueueDTO reqQueue = new QueueDTO();
		reqQueue.setCustomerId(customerProfile.getCustomerId());
		reqQueue.setLang(customerProfile.getAppLanguage());
		reqQueue.setActionType(action.name());
		reqQueue.setNotificationChannel(NotificationChannels.MESSAGE);
		reqQueue.setLang(language.name());
		reqQueue.setCodeConstant(code);
		producer.sendMsgToTopic(reqQueue);
	}

}
