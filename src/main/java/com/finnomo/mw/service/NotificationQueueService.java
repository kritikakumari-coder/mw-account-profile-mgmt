package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.MoEngageLogger;
import com.finnomo.mw.dto.MoengagePIIRequestDTO;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationQueueService {

	@Autowired
	private Producer producer;
	
	@Autowired
	private Utility utility;

	@Value("${moengage.pii.api.url}")
	private String moengagePIIAPIURL;

	@Value("${moengage.api.pii.username}")
	private String moengageUsername;

	@Value("${moengage.api.pii.password}")
	private String moengagePassword;

	@Value("${external.routing.url}")
	private String externalRoutingUrl;

	@Value("${moengage.event.consumer}")
	private String moengageEventConsumer;

	@Value("${moengage.mobile.number.prefix}")
	private String mobileNumberPrefix;

	@Autowired
	private WebClient.Builder webClientBuilder;

	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	KafkaTemplate<String, String> kafkaTemplate;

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

	@Async
	public void callMoengageCustomerPIIAPI(CustomerProfile profile, String correlationID) {
		try {
			log.info("calling moengage customer PII API for profile: {},correlationID: {}", profile, correlationID);
			String mobileNumber = null;
			if (StringUtils.isNotBlank(profile.getMobile()) && !profile.getMobile().startsWith(mobileNumberPrefix)) {
				mobileNumber = mobileNumberPrefix + profile.getMobile();
				log.info("Mobile number after adding prefix: {}", mobileNumber);
			} else {
				mobileNumber = profile.getMobile();
			}
			MoengagePIIRequestDTO moengagePIIRequestDTO = MoengagePIIRequestDTO.builder()
					.type("transition")
					.elements(Arrays.asList(MoengagePIIRequestDTO.Element.builder()
							.type("customer")
							.customer_id(profile.getCustomerId().toString())
							.attributes(MoengagePIIRequestDTO.Attributes.builder()
									.email(profile.getEmail())
									.mobile_number(mobileNumber)
									.build())
							.build()))
					.build();
			log.info("MoEngage PII requestDTO: {}", moengagePIIRequestDTO);
			MDC.put(ApplicationConstants.CORRELATION_ID, correlationID);
			String credentials = moengageUsername + ":" + moengagePassword;
			log.info("Sending transition request to MoEngage API asynchronously: {}", moengagePIIAPIURL);
			MoEngageLogger logger = MoEngageLogger.builder()
					.requestBody(objectMapper.writeValueAsString(moengagePIIRequestDTO))
					.createTimestamp(new Timestamp(System.currentTimeMillis()))
					.moengageUrl(moengagePIIAPIURL)
					.build();

			final WebClient webClient = webClientBuilder.build();

			webClient.post()
					.uri(externalRoutingUrl)
					.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
					.header(HttpHeaders.AUTHORIZATION,
							"Basic " + Base64.getEncoder().encodeToString(credentials.getBytes()))
					.header("extUrl",
							Base64.getEncoder().encodeToString(moengagePIIAPIURL.getBytes()))
					.bodyValue(moengagePIIRequestDTO)
					.retrieve()
					.toEntity(String.class)
					.subscribe(
							responseEntity -> {
								log.info("Response received from MoEngage PII API: {}", responseEntity);

								int statusCode = responseEntity.getStatusCode().value();
								HttpHeaders responseHeaders = responseEntity.getHeaders();
								String response = responseEntity.getBody();

								logger.setStatusCode(statusCode);
								logger.setResponseBody(response);
								logger.setUpdateTimestamp(new Timestamp(System.currentTimeMillis()));

								String correlationId = responseHeaders.getFirst(ApplicationConstants.CORRELATION_ID);
								log.info("Correlation ID from MoEngage response: {}", correlationId);
								logger.setRequestId(correlationId);

								try {
									ObjectMapper mapper = new ObjectMapper();
									JsonNode jsonNode = mapper.readTree(response);

									String status = jsonNode.has("status")
											? jsonNode.get("status").asText()
											: null;

									String message = jsonNode.has("message")
											? jsonNode.get("message").asText()
											: null;

									String responseId = jsonNode.has("req_id")
											? jsonNode.get("req_id").asText()
											: null;

									log.info("Status: {}, Message: {} , Response ID: {}", status, message,
											responseId);

									logger.setResponseId(responseId);
									logger.setStatusMessage(message);

								} catch (JsonProcessingException e) {
									log.error("Exception occurred while processing JSON: {}",
											ExceptionUtils.getStackTrace(e));

								}
								try {
									sendMoengagePIIEvent(logger);
								} catch (JsonProcessingException e) {
									log.error("Error sending MoEngage PII event: {}", ExceptionUtils.getStackTrace(e));
								}
							},
							error -> {

								if (error instanceof WebClientResponseException) {
									WebClientResponseException ex = (WebClientResponseException) error;

									logger.setStatusCode(ex.getStatusCode().value());
									logger.setResponseBody(ex.getResponseBodyAsString());

									String correlationId = ex.getHeaders()
											.getFirst(ApplicationConstants.CORRELATION_ID);
									log.info("Correlation-id from error response: {}", correlationId);
									logger.setRequestId(correlationId);
								} else {
									log.info(
											"Error is not a WebClientResponseException, setting status code to internal server error");
									logger.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
								}

								logger.setStatusMessage(error.getMessage());

								log.debug("Saving MoEngage logger entry for failed request");
								try {
									sendMoengagePIIEvent(logger);
								} catch (JsonProcessingException e) {
									log.error("Error sending MoEngage PII event: {}", ExceptionUtils.getStackTrace(e));
								}
							});

		} catch (Exception e) {
			log.error("Error calling moengage customer PII API for profile: {},correlationID: {} -> {}", profile,
					correlationID,
					ExceptionUtils.getStackTrace(e));
		}
	}

	private void sendMoengagePIIEvent(MoEngageLogger logger) throws JsonProcessingException {
		log.info("publishing MoEngage PII event logger to kafka: {}, topic: {}", logger, moengageEventConsumer);
		Message<String> kafkaMessageMoengagePIIEvent = MessageBuilder
				.withPayload(objectMapper.writeValueAsString(logger))
				.setHeader(KafkaHeaders.TOPIC, moengageEventConsumer)
				.setHeader(ApplicationConstants.CORRELATION_ID,
						utility.getCorrelationIdForNextCall(ApplicationConstants.MOENGAGE_PII_EVENT))
				.build();
		kafkaTemplate.send(kafkaMessageMoengagePIIEvent);
		log.info("MoEngage PII event published to kafka successfully");
	}

}
