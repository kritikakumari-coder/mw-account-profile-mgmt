package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.BulkActivateAgents;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ActivateAgentServiceImpl implements ActivateAgentService {

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private AgentDetailRepository agentDetailRepo;

	@Autowired
	private CustomerAuthRepository customerAuthRepo;

	@Override
	public ResponseDTO bulkActivateAgents(HttpServletRequest request, BulkActivateAgents model) {
		try {
			String currentTime = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Timestamp(new Date().getTime()));
			if (model.getUserIds() == null || model.getUserIds().length == 0) {
				log.info("Request with input " + model + " have user  id list with 0 length -- Request rejected");
				return responseDTOBuilder.build(ResponseCodeConstant.EMPTY_USER_LIST);
			}
			for (int id : model.getUserIds()) {
				log.debug("Activating agent with agent Id : {}",id);
				AgentDetail profile = agentDetailRepo.findByCustomerId((long) id);
				if (profile != null) {
					log.debug("Customer id for agent with agent is : {}",profile.getCustomerId());
					CustomerAuth customerAuth = CustomerAuth.builder().customerId(profile.getCustomerId()).build();
					Map<String, Object> updateParams = new HashMap<>();
					updateParams.put(ApplicationConstants.IS_ENABLED, true);
					if (profile.getTechUserId() != null) {
						log.info("Updated auth table for customer id : {}",profile.getCustomerId());
						customerAuthRepo.update(updateParams, customerAuth);
					}
					updateParams = new HashMap<>();
					updateParams.put("updateTimestamp", currentTime);
					log.info("Updating agent details record.");
					agentDetailRepo.updateAgentProfile(profile.getAgentDetailId().toString(), updateParams);
				}
			}
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_BULK_UPDATE_SUCCESS);
		} catch (Exception e) {
			log.error("Error occured while bulk activating agents : {}",e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
	}

}
