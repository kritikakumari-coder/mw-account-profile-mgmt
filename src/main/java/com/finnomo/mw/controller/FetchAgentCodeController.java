package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.service.AgentCodeConfigService;
import com.finnomo.mw.service.AgentFetchServiceImpl;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.AGENT)
@Slf4j
public class FetchAgentCodeController {

	@Autowired
	private AgentCodeConfigService agentCodeConfigService;
	
	@Autowired
	private AgentFetchServiceImpl agentFetchService;

	@GetMapping(value = APIConstants.FETCH)
	public ResponseEntity<ResponseDTO> fetchAgentCodeList(HttpServletRequest request, @RequestParam AgentType agentType,
			@PageableDefault(page = 0, size = 1, sort = { "agentCode" }) Pageable pageable) {
		log.info("fetchAgentCodeList started for agentType: {}", agentType);
		ResponseDTO responseDTO = agentCodeConfigService.getAgentCodeConfig(request, pageable, agentType);
		log.info("fetchAgentCodeList completed for agentType: {}", agentType);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.UPDATE)
	public ResponseEntity<ResponseDTO> updateAgentCodeConfig(HttpServletRequest request,
			@RequestBody AgentCodeConfigDto agentCodeConfigDto) {
		log.info("updateAgentCodeConfig started request: {}", agentCodeConfigDto);
		ResponseDTO responseDTO = agentCodeConfigService.updateAgentCodeConfig(request, agentCodeConfigDto);
		log.info("updateAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.SAVE)
	public ResponseEntity<ResponseDTO> saveAgentCodeConfig(HttpServletRequest request,
			@RequestBody AgentCodeConfigDto agentCodeConfigDto) {
		log.info("saveAgentCodeConfig started request: {}", agentCodeConfigDto);
		ResponseDTO responseDTO = agentCodeConfigService.saveAgentCodeConfig(request, agentCodeConfigDto);
		log.info("saveAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
	
	@GetMapping(value = "/{agentId}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> fetchAgentDetails(HttpServletRequest request,
			@PathVariable String agentId) {
		log.info("Fetching agent data with agentId : {}", agentId);
		ResponseDTO responseDto = agentFetchService.getAgentDetails(request, agentId, APIConstants.DATA);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
