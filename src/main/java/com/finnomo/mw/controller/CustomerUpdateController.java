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
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.ProfileUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.ProfileUpdateService;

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
	public ResponseEntity<Object> update(HttpServletRequest request,
			@Valid @RequestBody ProfileUpdateDTO profileUpdateDTO) {
		log.info("update() started at: {} with request: {}", LocalDateTime.now(), profileUpdateDTO);
		ResponseDTO responseDto = profileUpdateService.update(request, profileUpdateDTO);
		log.info("update() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}
	
	@PostMapping(value = APIConstants.EMAIL)
	public ResponseEntity<Object> updateCustomerEmail(HttpServletRequest request,
			@Valid @RequestBody EmailDto emailDto) {
		log.info("updateCustomerEmail() started at: {} with request: {}", LocalDateTime.now(), emailDto);
		ResponseDTO responseDto = profileUpdateService.update(request, emailDto);
		log.info("updateCustomerEmail() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

}
