/**
 * 
 */
package com.finnomo.mw.controller;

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
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.constants.SwaggerConstants;
import com.finnomo.mw.dto.ListAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.ListAgentService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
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
	@ApiOperation(value = SwaggerConstants.GET_AGENT_LIST_OPEN_API, consumes = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses(value = {
			@ApiResponse(code = ResponseCodeConstant.EXCEPTION_CODE, message = ResponseConstant.ERROR_MSG, response = ResponseDTO.class),
			@ApiResponse(code = ResponseCodeConstant.SUCCESS_CODE, message = ResponseConstant.SUCCESS_STATUS, response = ResponseDTO.class),
			@ApiResponse(code = ResponseCodeConstant.FAILURE_CODE, message = ResponseConstant.FAILURE_STATUS, response = ResponseDTO.class)
	})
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

}
