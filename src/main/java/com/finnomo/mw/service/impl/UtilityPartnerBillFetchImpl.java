package com.finnomo.mw.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.service.UtilityPartnerBillFetch;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class UtilityPartnerBillFetchImpl implements UtilityPartnerBillFetch {

    @Value("${topic.utility.bill.fetch}")
    private String utilityBillFetchTopic;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    public void fetchPartnerBillDetails(HttpServletRequest request, SearchDto searchDto, ResponseDTO responseDto) {
        String correlationId = request.getHeader(ApplicationConstants.CORRELATION_ID);
        executorService.submit(() -> utilityAsyncBillFetch(correlationId, searchDto,responseDto));
    }

    private void utilityAsyncBillFetch(String correlationID,SearchDto searchDto, ResponseDTO responseDto){
        try {
            MDC.put(ApplicationConstants.CORRELATION_ID, correlationID);
            if(ResponseCodeConstant.SUCCESS_CODE > responseDto.getStatusCode()){
                return;
            }
            if(!CollectionUtils.isEmpty(searchDto.getCustomerIds())){
                log.info("fetchPartnerBillDetails initiating-> request: {}", responseDto);
                Long customerId = searchDto.getCustomerIds().get(0);
                utilityBillFetch(correlationID,customerId);
            }
        }catch (Exception ex){
            log.error("Exception in fetchPartnerBillDetails : {}", ex.getMessage());
        }
        finally {
            log.info("fetchPartnerBillDetails completed-> request: {}", responseDto);
        }
    }

    private void utilityBillFetch(String correlationID,Long customerId){
        try{
            QueueDTO queueDTO = QueueDTO.builder().customerId(customerId).build();
            Message<String> kafkaMessage = MessageBuilder
                    .withPayload(objectMapper.writeValueAsString(queueDTO))
                    .setHeader(KafkaHeaders.TOPIC, utilityBillFetchTopic)
                    .setHeader("X-CorrelationID", correlationID)
                    .build();
            kafkaTemplate.send(kafkaMessage);
            log.info("Utility Bill fetch Event sent for customerId : {}",customerId);
        } catch (Exception e) {
            log.error("Error Producing Kafka Event : {} : {}",e, e.getMessage());
        }
    }
}
