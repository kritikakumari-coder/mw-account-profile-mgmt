package com.finnomo.mw.backgroundjobs;

import java.time.LocalDateTime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.config.CronConfig;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.CronStatusMessage;
import com.finnomo.mw.service.R2PTransferServiceImpl;
import com.finnomo.mw.util.DateUtility;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MerchantPaymentLinkCron {

    @Value("${topic.cron.final.status}")
    private String topic;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MerchantPaymentLinkCronService merchantPaymentLinkCronService;

    @Autowired
    private R2PTransferServiceImpl r2PTransferService;

    public static final String X_CORRELATION_ID = "X-CorrelationID";
    private static final String ALREADY_RUNNING_CRON_LOG = "{} : is already running so rejecting this execution ::: At {}";
    public static final String MERCHANT_PAYMENT_LINK_EXPIRY = "merchant.payment.link.expiry";
    public static final String REQUEST_MONEY_LINK_EXPIRY = "request.money.link.expiry";
    public static final String ERROR = "Error {} : {}, {}";
    public static final String STARTED_AT_LOG = " Started At : {}";
    public static final String ENDED_AT_LOG = " Ended At : {}";


    @KafkaListener(topics = "${merchant.payment.link.expiry}", groupId = "${spring.kafka.consumer.group-id}")
    public void expirePaymentLinkCron(@Header(X_CORRELATION_ID) String correlationID) throws JsonProcessingException {

        CronStatusMessage cronStatusMessage = null;
        MDC.put(X_CORRELATION_ID, correlationID);
        String cronName = MERCHANT_PAYMENT_LINK_EXPIRY;

        if (Boolean.TRUE.equals(CronConfig.isCronRunning(cronName))) {
            log.info(ALREADY_RUNNING_CRON_LOG, cronName, DateUtility.getCurrentTimeStamp());
            return;
        }
        try {
            CronConfig.markCronRunning(cronName);
            log.info(cronName + STARTED_AT_LOG, LocalDateTime.now());
            merchantPaymentLinkCronService.expirePaymentLink();


        } catch (Exception e) {
            log.error(ERROR, cronName, e.getMessage(), ExceptionUtils.getStackTrace(e));
            cronStatusMessage = new CronStatusMessage(ResponseConstant.FAILURE, e.getMessage(), correlationID);
        } finally {
            CronConfig.markCronCompleted(cronName);
            log.info(cronName + ENDED_AT_LOG, LocalDateTime.now());

            try {
                kafkaTemplate.send(topic, objectMapper.writeValueAsString(cronStatusMessage));
            } catch (JsonProcessingException e) {
                log.error("Error processing JSON: {}", e.getMessage());
            }
        }
    }



    @KafkaListener(topics = "${request.money.link.expiry}", groupId = "${spring.kafka.consumer.group-id}")
    public void expireR2PPaymentLink(@Header(X_CORRELATION_ID) String correlationID) throws JsonProcessingException {

        CronStatusMessage cronStatusMessage = null;
        MDC.put(X_CORRELATION_ID, correlationID);
        String cronName = REQUEST_MONEY_LINK_EXPIRY;
        log.info("[{}] Listener triggered. correlationID={}", cronName, correlationID);

        try {
            //expiring r2p payment link
            log.info("[{}] Starting payment link expiration at {}", cronName, LocalDateTime.now());
            r2PTransferService.expirePaymentLink();
            log.info("[{}] expirePaymentLink() completed successfully at {}", cronName, LocalDateTime.now());
        } catch (Exception e) {
            log.error(ERROR, cronName, e.getMessage(), ExceptionUtils.getStackTrace(e));
            cronStatusMessage = new CronStatusMessage(ResponseConstant.FAILURE, e.getMessage(), correlationID);
        } finally {
            log.info("{} JOB Ended At : {}", cronName, LocalDateTime.now());
            CronConfig.markCronCompleted(cronName);
            log.info("[{}] CronConfig.markCronCompleted() called", cronName);
            log.info(cronName + ENDED_AT_LOG, LocalDateTime.now());

            try {
                log.info("Sending cron status message to Kafka topic: {}", topic);
                kafkaTemplate.send(topic, objectMapper.writeValueAsString(cronStatusMessage));
                log.info("Cron status message sent to Kafka topic: {}", topic);
            } catch (JsonProcessingException e) {
                log.error("Error processing JSON: {}", e.getMessage());
            }
            log.info("[{}] complete. correlationID={}", cronName, correlationID);
        }
    }



}
