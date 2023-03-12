package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.SwaggerConstants.DELINK_CUSTOMER_FAILURE_DESCRIPTION;
import static com.finnomo.mw.constants.SwaggerConstants.DELINK_CUSTOMER_SUCCESS_DESCRIPTION;
import static com.finnomo.mw.constants.SwaggerConstants.FAILURE_CODE;
import static com.finnomo.mw.constants.SwaggerConstants.SUCCESS_CODE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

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
import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.DelinkCustomerAccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(APIConstants.API_VERSIONING)
@Slf4j
public class DelinkCustomerAccountController {
	
	@Autowired
	private DelinkCustomerAccountService boService;
	
	@PostMapping(value = { APIConstants.DELINK_CUSTOMER_ACCOUNT })
	@Operation(summary = "This API is used to delink its account in case of number changed and number lost")
	@ApiResponses(value = {
			@ApiResponse(responseCode = SUCCESS_CODE, description = DELINK_CUSTOMER_SUCCESS_DESCRIPTION, content = {
					@Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ResponseDTO.class)) }),
			@ApiResponse(responseCode = FAILURE_CODE, description = DELINK_CUSTOMER_FAILURE_DESCRIPTION, content = @Content) })
	public ResponseEntity<Object> delinkCustomerAccount(HttpServletRequest request,
			@Valid @RequestBody DelinkRequestDTO delinkRequestDTO) {
		String api = APIConstants.DELINK_CUSTOMER_ACCOUNT;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = boService.delinkCustomerAccount(request, delinkRequestDTO, api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
