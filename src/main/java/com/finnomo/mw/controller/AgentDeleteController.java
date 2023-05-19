package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.AgentUpdateService;

import lombok.extern.slf4j.Slf4j;
@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH + APIConstants.AGENT)
@Slf4j
public class AgentDeleteController {
	
	@Autowired
	private AgentUpdateService agentUpdateService;

	@PostMapping(path = APIConstants.UPDATE_AGENT_DETAILS)
	public ResponseEntity<Object> updateAgent(@Valid @RequestBody DeleteBOAgentDTO deleteBOAgentDTO, HttpServletRequest request) {
		String api = APIConstants.UPDATE_AGENT_DETAILS;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = agentUpdateService.deleteAgent(request,deleteBOAgentDTO);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);

		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}