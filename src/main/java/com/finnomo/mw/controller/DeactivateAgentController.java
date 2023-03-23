package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.SwaggerConstants.DELINK_CUSTOMER_FAILURE_DESCRIPTION;
import static com.finnomo.mw.constants.SwaggerConstants.FAILURE_CODE;
import static com.finnomo.mw.constants.SwaggerConstants.SUCCESS_CODE;
import static com.finnomo.mw.constants.SwaggerConstants.BULK_DEACTIVATE_AGENT_SUCCESS_DESCRIPTION;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.BulkActivateAgents;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.DeactivateAgentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.AGENT)
public class DeactivateAgentController {

	@Autowired
	private DeactivateAgentService deactivateDeactivateAgent;

	@PostMapping(value = { APIConstants.BULK_DEACTIVATE })
	@Operation(summary = "This API is used to delink its account in case of number changed and number lost")
	@ApiResponses(value = {
			@ApiResponse(responseCode = SUCCESS_CODE, description = BULK_DEACTIVATE_AGENT_SUCCESS_DESCRIPTION, content = {
					@Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ResponseDTO.class)) }),
			@ApiResponse(responseCode = FAILURE_CODE, description = DELINK_CUSTOMER_FAILURE_DESCRIPTION, content = @Content) })
	public ResponseEntity<Object> bulkActivateAgents(HttpServletRequest request,
			@RequestBody BulkActivateAgents model) {
		log.info("Incoming request for deactivating bulk agents with input " + model);
		ResponseDTO responseDTO = deactivateDeactivateAgent.bulkDeactivateAgents(request, model);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
