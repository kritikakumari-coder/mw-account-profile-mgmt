package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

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
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.AgentUpdateReqDTO;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.FetchAgentDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.AgentFetchServiceImpl;
import com.finnomo.mw.service.AgentUpdateService;
import com.finnomo.mw.service.FetchService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING)
@Slf4j
public class AgentController {

	@Autowired
	private AgentUpdateService agentUpdateService;

	@Autowired
	private AgentFetchServiceImpl agentFetchService;

	@Autowired
	private FetchService fetchService;

	@PostMapping(path = APIConstants.FETCH + APIConstants.AGENT + APIConstants.UPDATE_AGENT_DETAILS)
	public ResponseEntity<Object> updateAgent(@Valid @RequestBody DeleteBOAgentDTO deleteBOAgentDTO,
			HttpServletRequest request) {
		String api = APIConstants.UPDATE_AGENT_DETAILS;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = agentUpdateService.deleteAgent(request, deleteBOAgentDTO);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);

		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.FETCH + APIConstants.AGENT
			+ APIConstants.DATA, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch agent Data")
	public ResponseEntity<Object> fetchAgentData(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchAgentDTO fetchDto) {
		log.info("Fetching agent data with mobile : {}", fetchDto.getMobile());
		ResponseDTO responseDto = agentFetchService.getAgentData(request, fetchDto, APIConstants.DATA);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@GetMapping(value = APIConstants.FETCH + APIConstants.AGENT
			+ "/{agentId}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to get agent details by agentId")
	public ResponseEntity<ResponseDTO> fetchAgentDetails(HttpServletRequest request, @PathVariable String agentId) {
		log.info("Fetching agent data with agentId : {}", agentId);
		ResponseDTO responseDto = agentFetchService.getAgentDetails(request, agentId);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.DOWNLOAD + APIConstants.AGENTS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch org agents")
	public ResponseEntity<ResponseDTO> downloadOrgAgentDetail(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = 1, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAgentDetail started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_AGENT,
				pageable);

		log.info("viewOrgAgentDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.UPDATE + APIConstants.AGENT)
	@Operation(summary = "This API is used to update an agent")
	public ResponseEntity<ResponseDTO> updateAgent(HttpServletRequest request,
			@Valid @RequestBody AgentUpdateReqDTO agentUpdateDto) {
		log.info("updateStore() started with request: {}", agentUpdateDto);
		ResponseDTO responseDTO = agentUpdateService.updateAgent(request, agentUpdateDto);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	private void setOrganizationUserType(FetchDto fetchDto) {
		fetchDto.setUserType(fetchDto.getUserType() == null ? UserType.ORGANIZATION : fetchDto.getUserType());
	}

}