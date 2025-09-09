package com.finnomo.mw.service;

import java.io.StringWriter;
import java.net.URI;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationQueueService {

	@Autowired
	private Producer producer;

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private Utility utility;

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private WebClientUtility webClient;

	@Value("${notification.topic.name}")
    private String notificationTopicName;

    @Value("${mw.notification.url1}")
    private String notificationServiceUrl;

    @Value("${transition.event.consumer}")
    private String transitionEventConsumer;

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

	public void pushTransitionEvent(Long eventId, CustomerProfile customerProfile,Long customerId, Map<String, String> dataMap) {
		try {
			// Get transaction event attributes using WebClient
			log.info("pushing transition event for eventId: {} with dataMap: {} and customerId: {}", eventId, dataMap, customerId);
			Map<String, String> eventAttributes = getTransactionEventAttributes(eventId);
			if (eventAttributes == null) {
				log.info("No event attributes found for eventId: {}", eventId);
				return;
			}
			if (customerProfile == null) {
				if (customerId != null) {
					customerProfile = customerProfileRepository.findByCustomerId(customerId);
				}
			}

			Map<String, Object> dataModel = new HashMap<>();
			if (customerProfile != null) {
				dataModel.put("c", customerProfile);
			}
			if (dataMap != null) {
				dataModel.put("o", dataMap);
			}
			String eventAttributesString = getEventAttributes(eventAttributes.get("eventAttributes"), dataModel);
			if (StringUtils.isBlank(eventAttributesString)) {
				log.info("No event attributes string found for eventId: {}", eventId);
				return;
			}

			// Build event data with all TransitionElement parameters
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("transitionType", eventId == 0 ? "customer" : "event");
			eventData.put("customerId", customerProfile != null ? customerProfile.getCustomerId() : null);
			eventData.put("deviceId", customerProfile!=null && StringUtils.isNotEmpty(customerProfile.getCustomerTrustedDeviceid()) ? customerProfile.getCustomerTrustedDeviceid() : Utility.getRequest()!=null ? Utility.getDeviceId(Utility.getRequest()) : null);
			eventData.put("action", eventAttributes.get("eventName"));
			eventData.put("attributes", eventAttributesString);
			eventData.put("platform", Utility.getRequest()!=null ? Utility.getRequest().getHeader(ApplicationConstants.DEVICE_TYPE) : null);
			eventData.put("appVersion", Utility.getRequest()!=null ? Utility.getRequest().getHeader(ApplicationConstants.APP_VERSION) : null);
			eventData.put("currentTime",
					DateUtility.getDateTimeFromPattern(new Date(), DateUtility.YYYY_MM_DD_T_HHMMSS));
			eventData.put("userTimezoneOffset", ApplicationConstants.MOENGAGE_USER_TIMEZONE_OFFSET);

			// Create Kafka message
			Message<String> kafkaMessage = MessageBuilder
					.withPayload(objectMapper.writeValueAsString(eventData))
					.setHeader(KafkaHeaders.TOPIC, transitionEventConsumer)
					.setHeader(ApplicationConstants.CORRELATION_ID,
							utility.getCorrelationIdForNextCall(ApplicationConstants.MW_ACCOUNT_PROFILE_MGMT ))
					.build();

			kafkaTemplate.send(kafkaMessage);
			log.info("Transition event pushed successfully for eventId: {}", eventId);

		} catch (Exception e) {
			log.error("Error occurred in pushTransitionEvent -> {}", e.getLocalizedMessage());
		}
	}

	@SuppressWarnings("unchecked")
	private Map<String, String> getTransactionEventAttributes(Long eventId) {
		try {
			URI uri = new URI(notificationServiceUrl + "/findTransitionEventAttribute/" + eventId);
			log.info("Calling notification service to get event attributes for eventId: {}, uri: {}", eventId, uri);

			ResponseDTO responseDTO = webClient.callNotificationService(uri.toString());
			log.info("response from notification service : {}", responseDTO);
			if (responseDTO != null && responseDTO.getData() != null) {
				log.info("Successfully retrieved event attributes for eventId: {}", eventId);
				return (Map<String, String>) responseDTO.getData();
			} else {
				log.warn("No event attributes found for eventId: {}", eventId);
				return null;
			}

		} catch (Exception e) {
			log.error("Error getting transition event attributes for eventId: {} -> {}", eventId,
					ExceptionUtils.getStackTrace(e));
			return null;
		}
	}

	private String getEventAttributes(String templateString, Map<String, Object> dataModel) {
        try {
            Configuration cfg = new Configuration(Configuration.VERSION_2_3_30);
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.IGNORE_HANDLER);
    
            //Create a template from the string
            Template template = new Template("transactionTemplate", templateString, cfg);
    
            //Merge template with data model
            StringWriter out = new StringWriter();
            template.process(dataModel, out);
            
            return out.toString();

        } catch (Exception e) {
            log.error("Error getting event attributes for templateString: {} -> {}", templateString, e.getLocalizedMessage());
            return null;
        }
    }

}
