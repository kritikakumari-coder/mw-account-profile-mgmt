package com.finnomo.mw;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.dto.MsisdnDetailsDTO;
import com.finnomo.mw.service.QuestionServiceImpl;

class QuestionServiceImplTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private MsisdnDetailsDTO msisdnDetailsDTO;

    @InjectMocks
    private QuestionServiceImpl questionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void fetchQuestions_shouldReturnSuccessResponse() {
        // TODO: Implement test case
    }

    @Test
    void fetchQuestions_shouldReturnNoDataFoundResponse() {
        // TODO: Implement test case
    }

    @Test
    void fetchQuestions_shouldReturnExceptionResponse() {
        // TODO: Implement test case
    }

    @Test
    void submitAnswers_shouldReturnSuccessResponse() {
        // TODO: Implement test case
    }

    @Test
    void submitAnswers_shouldReturnLessCorrectAnswersResponse() {
        // TODO: Implement test case
    }

    @Test
    void submitAnswers_shouldReturnExceptionResponse() {
        // TODO: Implement test case
    }
}