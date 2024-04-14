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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.dto.AMLRequestDTO;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class AmlService {

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private Utility utility;

	@Value("${topic.trigger.aml.check}")
	private String topicAmlCheck;

	private final String className = this.getClass().getSimpleName();
	public void sendAmlRequest(AMLRequestDTO amlRequestDTO) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			log.info(className + " : Calling AML Check service");
			Message<String> kafkaMessage = MessageBuilder
					.withPayload(objectMapper.writeValueAsString(amlRequestDTO))
					.setHeader(KafkaHeaders.TOPIC, topicAmlCheck)
					.setHeader(ApplicationConstants.CORRELATION_ID,
							utility.getCorrelationIdForNextCall(ApplicationConstants.MW_ACCOUNT_PROFILE_MGMT))
					.build();
			kafkaTemplate.send(kafkaMessage);
			log.info(className + " : Calling AML Check service done");
		} catch (JsonProcessingException e) {
			log.info(className + " : Exception in regulatoryChecks: {}", e.getMessage());
		}

	}

}
