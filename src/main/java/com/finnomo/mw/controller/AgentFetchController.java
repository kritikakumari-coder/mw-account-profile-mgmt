package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.FetchAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.AgentFetchServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH + APIConstants.AGENT)
@Slf4j
public class AgentFetchController {

	@Autowired
	private AgentFetchServiceImpl agentFetchService;

	@PostMapping(value = APIConstants.DATA, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch agent Data")
	public ResponseEntity<Object> fetchAgentData(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchAgentDTO fetchDto) {
		log.info("Fetching agent data with mobile : {}", fetchDto.getMobile());
		ResponseDTO responseDto = agentFetchService.getAgentData(request, fetchDto, APIConstants.DATA);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@GetMapping(value = "/{agentId}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to get agent details by agentId")
	public ResponseEntity<ResponseDTO> fetchAgentDetails(HttpServletRequest request, @PathVariable String agentId) {
		log.info("Fetching agent data with agentId : {}", agentId);
		ResponseDTO responseDto = agentFetchService.getAgentDetails(request, agentId, APIConstants.DATA);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
}
