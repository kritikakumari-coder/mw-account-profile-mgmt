package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
public class DeactivateAgentServiceImpl implements DeactivateAgentService {

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private AgentDetailRepository agentDetailRepo;

	@Autowired
	private CustomerAuthRepository customerAuthRepo;

	@Override
	public ResponseDTO bulkDeactivateAgents(HttpServletRequest request, BulkActivateAgents model) {
		try {
			if (model.getUserIds() == null || model.getUserIds().length == 0) {
				log.info("Request with input " + model + " have user  id list with 0 length -- Request rejected");
				return responseDTOBuilder.build(ResponseCodeConstant.EMPTY_USER_LIST);
			}
			for (int id : model.getUserIds()) {
				AgentDetail profile = agentDetailRepo.findByCustomerId((long) id);
				if (profile != null) {
					CustomerAuth customerAuth = CustomerAuth.builder().customerId(profile.getCustomerId()).build();
					Map<String, Object> updateParams = new HashMap<>();
					updateParams.put("isEnabled", false);
					if (profile.getTechUserId() != null) {
						customerAuthRepo.update(updateParams, customerAuth);
					}
				}
			}
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_BULK_UPDATE_SUCCESS);
		} catch (Exception e) {
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
	}
}
