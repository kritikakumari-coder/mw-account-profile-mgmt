package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.APIConstants.API_VERSIONING;
import static com.finnomo.mw.constants.APIConstants.UPDATE_MOBILE_EMAIL;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.MobileEmailUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.ProfileService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(value = API_VERSIONING)
@Slf4j
public class ProfileUpdateController {

	@Autowired
	private ProfileService profileService;

	@PostMapping(UPDATE_MOBILE_EMAIL)
	public ResponseEntity<Object> updateMobileEmail(HttpServletRequest request,
			@Valid @RequestBody MobileEmailUpdateDTO mobileEmailUpdateDTO) {

		log.info(ApplicationConstants.LOG_PREFIX + " , updateMobileEmail", UPDATE_MOBILE_EMAIL, null, null);

		mobileEmailUpdateDTO.setCustomerId(Utility.getCustomerId(request));

		ResponseDTO responseDto = profileService.updateMobileEmail(request, mobileEmailUpdateDTO);

		log.info(ApplicationConstants.LOG_PREFIX + " , updateMobileEmail completed with response {}",
				UPDATE_MOBILE_EMAIL, null, null, responseDto);

		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
