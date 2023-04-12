/**
 * 
 */
package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.SwaggerConstants.FAILURE_CODE;
import static com.finnomo.mw.constants.SwaggerConstants.SUCCESS_CODE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.SwaggerConstants;
import com.finnomo.mw.dto.ListAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.ListAgentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.AGENT_LIST)
@Slf4j
public class ListAgentController {
	
	@Autowired
	ListAgentService<ListAgentDTO,ResponseDTO> listAgentService;
	
	
	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary =  SwaggerConstants.GET_AGENT_LIST_OPEN_API)
	@ApiResponses(value = {
			@ApiResponse(responseCode = SUCCESS_CODE, description = SUCCESS_CODE, content = {
					@Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ResponseDTO.class)) }),
			@ApiResponse(responseCode = FAILURE_CODE, description = FAILURE_CODE, content = @Content) })
	public ResponseEntity<Object> getAgents(@Valid @RequestBody ListAgentDTO listAgentDTO, HttpServletRequest request,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		String api = APIConstants.AGENT_LIST;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = listAgentService.listAgents(pageable, listAgentDTO, request);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);

		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
	
	@PostMapping(value = APIConstants.GET_CUSTOMER_AGENT_CODE_LIST, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary =  SwaggerConstants.GET_CUSTOMER_AGENT_CODE_LIST)
	@ApiResponses(value = {
			@ApiResponse(responseCode = SUCCESS_CODE, description = SUCCESS_CODE, content = {
					@Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ResponseDTO.class)) }),
			@ApiResponse(responseCode = FAILURE_CODE, description = FAILURE_CODE, content = @Content) })
	public ResponseDTO getCustomerAgentList(HttpServletRequest request,
			@PageableDefault(page = 0, size = 1, sort = { "agentCode" }) Pageable pageable) {
		String api = APIConstants.GET_CUSTOMER_AGENT_CODE_LIST;
		log.info(ApplicationConstants.LOG_PREFIX + ", GET_CUSTOMER_AGENT_CODE_LIST", api, null, null);
		ResponseDTO responseDTO = listAgentService.listAgents(pageable, api, request);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);
		return responseDTO;
	}
	

}
