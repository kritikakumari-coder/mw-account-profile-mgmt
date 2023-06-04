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
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalUpdateRequestDTO;
import com.finnomo.mw.service.TerminalUpdateService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.UPDATE)
@Slf4j
public class TerminalUpdateController {
	
	@Autowired
	TerminalUpdateService terminalUpdateService;
	
	@PostMapping(value = APIConstants.TERMINAL)
	@ApiOperation(value = "This API is used to Update Terminal", consumes = "application/json")
	@ApiResponses(value = {
			@ApiResponse(code = ResponseCodeConstant.SUCCESS_CODE, message = ResponseConstant.SUCCESS_STATUS, response = ResponseDTO.class),
			@ApiResponse(code = ResponseCodeConstant.FAILURE_CODE, message = ResponseConstant.FAILURE_STATUS, response = ResponseDTO.class) })
	public ResponseEntity<ResponseDTO> updateTerminal(HttpServletRequest request,
			@Valid @RequestBody TerminalUpdateRequestDTO updateDTO) {
		ResponseDTO responseDTO = terminalUpdateService.updateTerminal(request, updateDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
