package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;

import com.finnomo.mw.dto.MsisdnDetailsDTO;
import com.finnomo.mw.dto.SubmitAnswersDTO;

public interface QuestionService {

	ResponseEntity<Object> fetchQuestions(HttpServletRequest request, MsisdnDetailsDTO msisdnDetailsDTO, String api);

	ResponseEntity<Object> submitAnswers(HttpServletRequest request, SubmitAnswersDTO submitAnswerDTO, String api);
}