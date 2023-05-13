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
import com.finnomo.mw.dto.LockingGridAuditDTO;
import com.finnomo.mw.dto.LockingGridDTO;
import com.finnomo.mw.dto.ReportMasterDTO;
import com.finnomo.mw.model.CustomerAgentCode;
import com.finnomo.mw.model.LockGridHistory;
import com.finnomo.mw.model.LockingGrid;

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
	public void sendMsgToTopic(Object reportMasterEntity) {
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			ReportMasterDTO responseMasterdto = new ReportMasterDTO();

			if (reportMasterEntity instanceof LockingGrid) {
				LockingGridDTO lockingGridDTO = modelMapper.map(reportMasterEntity, LockingGridDTO.class);
				responseMasterdto.setLockingGridDTO(lockingGridDTO);
			} else if (reportMasterEntity instanceof LockGridHistory) {
				LockingGridAuditDTO lockingGridDTO = modelMapper.map(reportMasterEntity, LockingGridAuditDTO.class);
				responseMasterdto.setLockingGridAuditDTO(lockingGridDTO);
			} else if (reportMasterEntity instanceof CustomerAgentCode) {
				CustomerAgentCodeDTO resp = modelMapper.map(reportMasterEntity, CustomerAgentCodeDTO.class);
				responseMasterdto.setCustomerAgentCodeDTO(resp);
			}
			kafkaTemplate.send(topicTriggerIpayReport, objectMapper.writeValueAsString(responseMasterdto));
		} catch (Exception e) {
			log.error("Error occurred in producer -> {}", e.getLocalizedMessage());
		}
	}

}