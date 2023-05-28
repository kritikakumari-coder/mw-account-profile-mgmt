package com.finnomo.mw.controller;

import static org.springframework.http.HttpStatus.OK;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.EnableDisableBioDTO;
import com.finnomo.mw.dto.ProfileUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.ProfileUpdateService;

import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.UPDATE + APIConstants.CUSTOMER)
@Slf4j
public class CustomerUpdateController {

	@Autowired
	private ProfileUpdateService profileUpdateService;

	@PostMapping(value = APIConstants.PROFILE)
	@Operation(summary = "This API is used to update customer profile information")
	public ResponseEntity<Object> update(HttpServletRequest request,
			@Valid @RequestBody ProfileUpdateDTO profileUpdateDTO) {
		log.info("update() started at: {} with request: {}", LocalDateTime.now(), profileUpdateDTO);
		ResponseDTO responseDto = profileUpdateService.update(request, profileUpdateDTO);
		log.info("update() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.EMAIL)
	@Operation(summary = "This API is used to update customer email")
	public ResponseEntity<Object> updateCustomerEmail(HttpServletRequest request,
			@Valid @RequestBody EmailDto emailDto) {
		log.info("updateCustomerEmail() started at: {} with request: {}", LocalDateTime.now(), emailDto);
		String api = request.getRequestURI();
		ResponseDTO responseDto = profileUpdateService.update(api, request, emailDto);
		log.info("updateCustomerEmail() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = { APIConstants.ENABLE_DISABLE_BIO_DETAILS })
	@Operation(summary = "This API is used to Update the user Bio details in Mobile Money application. This api invalidates token on success response. So callee must manually logout user to continue")
	@ApiResponses({
			@ApiResponse(code = ResponseCodeConstant.BIOMETRIC_SUCCESS_CODE, message = "SUCCESS", response = ResponseDTO.class),
			@ApiResponse(code = 4001, message = "FAILURE", response = ResponseDTO.class),
			@ApiResponse(code = 5000, message = "EXCEPTION", response = ResponseDTO.class) })
	public ResponseEntity<Object> enableDisableBoiMatrix(HttpServletRequest request,
			@Valid @RequestBody EnableDisableBioDTO dto) {
		String api = APIConstants.ENABLE_DISABLE_BIO_DETAILS;
		log.info(ApplicationConstants.LOG_PREFIX + ", Enable Disable Bio", api, null, null);
		ResponseEntity<Object> responseObject = profileUpdateService.enableDisableBioDetails(request, dto);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseObject);
		return responseObject;
	}

}
