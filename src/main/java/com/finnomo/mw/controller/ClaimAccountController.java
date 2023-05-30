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
import com.finnomo.mw.constants.SwaggerConstants;
import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.MsisdnDetailsDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SubmitAnswersDTO;
import com.finnomo.mw.service.ClaimAccountService;
import com.finnomo.mw.service.QuestionService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.ACCOUNT)
public class ClaimAccountController {
	@Autowired
	private QuestionService questionService;
	@Autowired
	private ClaimAccountService claimAccountService;

	@PostMapping(value = { APIConstants.CLAIM_QUESTIONS })
	@Operation(summary = SwaggerConstants.CLAIM_QUESTIONS_OPEN_API)
	public ResponseEntity<ResponseDTO> fetchQuestions(HttpServletRequest request,
			@RequestBody MsisdnDetailsDTO msisdnDetailsDTO) {
		String api = APIConstants.CLAIM_QUESTIONS;
		log.info(ApplicationConstants.LOG_PREFIX + " , CLAIM_QUESTIONS", api, null, null);
		ResponseDTO responseDTO = questionService.fetchQuestions(request, msisdnDetailsDTO, api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);

	}

	@PostMapping(value = { APIConstants.CLAIM_ANSWERS })
	@Operation(summary = SwaggerConstants.CLAIM_ANSWER_OPEN_API)
	public ResponseEntity<ResponseDTO> submitAnswers(HttpServletRequest request,
			@Valid @RequestBody SubmitAnswersDTO submitAnswersDTO) {
		String api = APIConstants.CLAIM_ANSWERS;
		log.info(ApplicationConstants.LOG_PREFIX + " , SUBMIT_ANSWERS", api, null, null);
		ResponseDTO responseDTO = questionService.submitAnswers(request, submitAnswersDTO, api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = { APIConstants.CLAIM_ACCOUNT })
	@Operation(summary = SwaggerConstants.CLAIM_ACCOUNT_OPEN_API)
	public ResponseEntity<ResponseDTO> claimAccount(HttpServletRequest request,
			@Valid @RequestBody ClaimAccountDTO claimAccountDTO) {
		String api = APIConstants.CLAIM_ACCOUNT;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO responseDTO = claimAccountService.claimAccount(request, claimAccountDTO, api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
