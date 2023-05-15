package com.finnomo.mw.exception;

import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@ExceptionHandler(value = ValidationException.class)
	public ResponseEntity<ResponseDTO> handleProfileException(ValidationException e) {
		log.info("Onboard Exception: {}", ExceptionUtils.getStackTrace(e));
		ResponseDTO responseDTO = responseDTOBuilder.build(e.getCode(), e.getData(), e.getArgs());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@ExceptionHandler(value = WebClientException.class)
	public ResponseEntity<ResponseDTO> handleWebClientException(WebClientException e) {
		log.info("WebClientException: {}", ExceptionUtils.getStackTrace(e));
		ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE, e.getMessage());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@ExceptionHandler(value = Exception.class)
	public ResponseEntity<ResponseDTO> handleProfileException(Exception e) {
		log.info("Exception: {}", ExceptionUtils.getStackTrace(e));
		ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE, e.getMessage());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@ExceptionHandler(value = OnboardException.class)
	public ResponseEntity<ResponseDTO> handleProfileException(OnboardException e) {
		log.info("Onboard Exception: {}", ExceptionUtils.getStackTrace(e));
		ResponseDTO responseDTO = responseDTOBuilder.build(e.getCode(), e.getData(), e.getArgs());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
}
