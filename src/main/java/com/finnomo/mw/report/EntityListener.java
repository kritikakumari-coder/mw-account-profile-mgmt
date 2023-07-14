package com.finnomo.mw.report;

import javax.persistence.PostPersist;
import javax.persistence.PostUpdate;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.dto.CustomerAgentCodeDTO;
import com.finnomo.mw.dto.ReportMasterDTO;
import com.finnomo.mw.model.CustomerAgentCode;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EntityListener {
	@Value("${topic.trigger.ipay.report}")
	private String topicTriggerIpayReport;
	@Autowired
	KafkaTemplate<String, String> kafkaTemplate;
	@Autowired
	private ModelMapper modelMapper;

	@PostPersist
	@PostUpdate
	public void sendMsgToTopic(Object requestEntity) {
		ObjectMapper objectMapper = new ObjectMapper();
		try {

			ReportMasterDTO responseMasterdto = new ReportMasterDTO();

			if (requestEntity instanceof CustomerAgentCode) {
				log.info("Inside CustomerAgentCodeProducer");
				CustomerAgentCodeDTO customerAgentCodeDTO;
				customerAgentCodeDTO = modelMapper.map(requestEntity, CustomerAgentCodeDTO.class);
				responseMasterdto.setCustomerAgentCodeDTO(customerAgentCodeDTO);
				log.info("Inside CustomerAgentCodeProducer::customerAgentCodeDTO:{}", customerAgentCodeDTO);
			}
			kafkaTemplate.send(topicTriggerIpayReport, objectMapper.writeValueAsString(responseMasterdto));
		} catch (Exception e) {
			log.error("Error occurred in producer -> {}", e.getLocalizedMessage());
		}
	}

}
