package com.finnomo.mw.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.MoengagePIIRequestDTO;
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

	@Value("${moengage.pii.api.url}")
	private String moengagePIIAPIURL;

	@Value("${moengage.api.pii.username}")
	private String moengageUsername;

	@Value("${moengage.api.pii.password}")
	private String moengagePassword;

	@Value("${external.routing.url}")
	private String externalRoutingUrl;

	@Autowired
	private WebClient.Builder webClientBuilder;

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
		log.info("calling moengage customer PII API for profile: {},correlationID: {}", profile, correlationID);
		MoengagePIIRequestDTO moengagePIIRequestDTO = MoengagePIIRequestDTO.builder()
				.type("transition")
				.elements(Arrays.asList(MoengagePIIRequestDTO.Element.builder()
						.type("customer")
						.customer_id(profile.getCustomerId().toString())
						.attributes(MoengagePIIRequestDTO.Attributes.builder()
								.email(profile.getEmail())
								.mobile_number(profile.getMobileNumber())
								.build())
						.build()))
				.build();
		log.info("MoEngage PII requestDTO: {}", moengagePIIRequestDTO);
		MDC.put(ApplicationConstants.CORRELATION_ID, correlationID);
		// Create Basic Auth header
		String credentials = moengageUsername + ":" + moengagePassword;
		log.info("Sending transition request to MoEngage API asynchronously: {}", moengagePIIAPIURL);
		// Make the API call using WebClient asynchronously
		String response = webClientBuilder.build().post()
				.uri(externalRoutingUrl)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.header(HttpHeaders.AUTHORIZATION,
						"Basic " + java.util.Base64.getEncoder().encodeToString(credentials.getBytes()))
				.header("extUrl", java.util.Base64.getEncoder().encodeToString(moengagePIIAPIURL.getBytes()))
				.bodyValue(moengagePIIRequestDTO)
				.retrieve()
				.bodyToMono(String.class).block();
		log.info("Response from MoEngage API: {}", response);

	}

}
