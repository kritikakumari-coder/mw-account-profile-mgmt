package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.MsisdnDetailsDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SubmitAnswersDTO;

public interface QuestionService {

	ResponseDTO fetchQuestions(HttpServletRequest request, MsisdnDetailsDTO msisdnDetailsDTO, String api);

	ResponseDTO submitAnswers(HttpServletRequest request, SubmitAnswersDTO submitAnswerDTO, String api);
}