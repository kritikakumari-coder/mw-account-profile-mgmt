package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.EmailNotificationWrapper;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.util.MessageService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EngagementMasterService {

	@Autowired
	@Qualifier("api")
	private MessageService messageService;
	@Autowired
	private SmsQueueService smsQueueService;
	@Autowired
	private EmailQueueService emailQueueService;

	@Async
	public void sendEmailSmsAsync(Long requestId, LanguagesEnum language, String codeConstant,
			CustomerProfile customerProfile, Map<String, String> parameterMap, ClickAction action) {

		try {
			log.info("RequestId:{} , SEND ASYNC EMAIL/SMS STARTED  : {}, {}", requestId, customerProfile.getMobile(),
					customerProfile.getEmail());

			if (!StringUtils.isBlank(customerProfile.getMobile())) {

				smsQueueService.addNotificationRequest(customerProfile, codeConstant, null, language, action);
				log.info(ApplicationConstants.SMS_ADDED_QUEUE_LOG_PREFIX, requestId, codeConstant);

			}

			if (!StringUtils.isBlank(customerProfile.getEmail())) {

				EmailNotificationWrapper notificationWrapper = EmailNotificationWrapper.builder()
						.email(customerProfile.getEmail()).keyCode(codeConstant + EngagementConstants.EMAIL_TEXT)
						.requestId(requestId).parameterMap(new HashMap<>(parameterMap))
						.language(language != null ? language : LanguagesEnum.en).build();
				emailQueueService.addNotificationRequest(customerProfile, language, action);
				log.info("RequestId:{} , Email Code: {}, Email Text:{}, Email Added to Queue ", requestId, codeConstant,
						notificationWrapper);

			}

			log.info("RequestId:{} , SEND ASYNC EMAIL/SMS COMPLETED ", requestId);
		} catch (Exception e) {
			log.info(ApplicationConstants.ENGAGEMENT_ERROR_LOG_PREFIX, requestId, e.getMessage());
		}
	}

	@Async
	public void sendEmailSmsAsync(Long requestId, LanguagesEnum language, String codeConstant, CustomerProfile profile,
			Map<String, String> parameterMap, Integer emailTokenValidity) {

		try {
			log.info("RequestId:{} , SEND ASYNC EMAIL/SMS STARTED  : {}, {}", requestId, profile.getMobile(),
					profile.getEmail());

			if (!StringUtils.isBlank(profile.getMobile())) {

				smsQueueService.addNotificationRequest(profile, codeConstant, emailTokenValidity, language,
						ClickAction.EMAIL_VERIFY);
				log.info(ApplicationConstants.SMS_ADDED_QUEUE_LOG_PREFIX, requestId, codeConstant);

			}

			if (!StringUtils.isBlank(profile.getEmail())) {

				EmailNotificationWrapper notificationWrapper = EmailNotificationWrapper.builder()
						.email(profile.getEmail()).keyCode(codeConstant + EngagementConstants.EMAIL_TEXT)
						.requestId(requestId).parameterMap(new HashMap<>(parameterMap))
						.language(language != null ? language : LanguagesEnum.en).build();
				emailQueueService.addNotificationRequest(profile, emailTokenValidity, language, parameterMap);
				log.info("RequestId:{} , Email Code: {}, Email Text:{}, Email Added to Queue ", requestId, codeConstant,
						notificationWrapper);

			}

			log.info("RequestId:{} , SEND ASYNC EMAIL/SMS COMPLETED ", requestId);
		} catch (Exception e) {
			log.info(ApplicationConstants.ENGAGEMENT_ERROR_LOG_PREFIX, requestId, e.getMessage());
		}

	}
}
