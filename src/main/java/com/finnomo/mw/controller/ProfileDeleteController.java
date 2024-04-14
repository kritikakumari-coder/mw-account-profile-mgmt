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
import com.finnomo.mw.dto.UpdateAssignedTicketList;
import com.finnomo.mw.service.AgentUpdateService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.DELETE)
@Slf4j
public class ProfileDeleteController {

	@Autowired
	private AgentUpdateService agentUpdateService;

	@PostMapping(value = APIConstants.AGENT)
	@Operation(summary = "This API is used to delete Agent")
	public ResponseEntity<ResponseDTO> deleteAgent(HttpServletRequest request,
			@Valid @RequestBody DeleteBOAgentDTO agentUpdateDto) {
		log.info("updateStore() started with request: {}", agentUpdateDto);
		ResponseDTO responseDTO = agentUpdateService.deleteAgent(request, agentUpdateDto);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
	
	@PostMapping(path = APIConstants.BULK_UPDATE_AGENT_DETAILS)
	public ResponseEntity<Object> updateTicketAndDeleteAgent(@Valid @RequestBody UpdateAssignedTicketList agentUpdateDto, HttpServletRequest request) {
		String api = APIConstants.BULK_UPDATE_AGENT_DETAILS;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = agentUpdateService.updateTicketAndDeleteAgent(request,agentUpdateDto);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);

		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
