package com.finnomo.mw.service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.util.Utility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.NotificationChannels;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class Producer {
	@Value("${topic.name.producer}")
	private String topicName;
	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private Utility utility;

	public void sendMsgToTopic(QueueDTO queueRecord) {
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			Message<String> kafkaMessage = MessageBuilder
					.withPayload(objectMapper.writeValueAsString(queueRecord))
					.setHeader(KafkaHeaders.TOPIC, topicName)
					.setHeader(ApplicationConstants.CORRELATION_ID,
							utility.getCorrelationIdForNextCall(ApplicationConstants.MW_ACCOUNT_PROFILE_MGMT))
					.build();
			kafkaTemplate.send(kafkaMessage);
		} catch (Exception e) {
			log.error("Error occurred in producer -> {}", e.getLocalizedMessage());
		}
	}

	public void sendEmailAndSmsToTopic(QueueDTO queueRecord) {
		queueRecord.setNotificationChannel(NotificationChannels.EMAIL);
		sendMsgToTopic(queueRecord);

		queueRecord.setNotificationChannel(NotificationChannels.MESSAGE);
		sendMsgToTopic(queueRecord);
	}

	public void sendInAppNotificationToTopic(QueueDTO queueRecord) {
		queueRecord.setNotificationChannel(NotificationChannels.INAPP);
		sendMsgToTopic(queueRecord);
	}
}