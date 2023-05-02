package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.service.AgentCodeConfigService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.AGENT)
@Slf4j
public class FetchAgentCodeController {

	@Autowired
	private AgentCodeConfigService agentCodeConfigService;

	@GetMapping(value = APIConstants.FETCH)
	public ResponseEntity<ResponseDTO> fetchAgentCodeList(HttpServletRequest request, @RequestParam AgentType agentType,
			@PageableDefault(page = 0, size = 1, sort = { "agentCode" }) Pageable pageable) {
		log.info("fetchAgentCodeList started for agentType: {}", agentType);
		ResponseDTO responseDTO = agentCodeConfigService.getAgentCodeConfig(request, pageable, agentType);
		log.info("fetchAgentCodeList completed for agentType: {}", agentType);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
