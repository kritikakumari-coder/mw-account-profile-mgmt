package com.finnomo.mw;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.BulkActivateAgents;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.service.ActivateAgentServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;

class ActivateAgentServiceImplTest {

    @InjectMocks
    private ActivateAgentServiceImpl activateAgentService;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @Mock
    private AgentDetailRepository agentDetailRepository;

    @Mock
    private CustomerAuthRepository customerAuthRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void bulkActivateAgents_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        BulkActivateAgents model = new BulkActivateAgents();
        model.setUserIds(new int[]{1, 2, 3});

        AgentDetail agentDetail = new AgentDetail();
        agentDetail.setCustomerId(1L);
        agentDetail.setTechUserId(String.valueOf(123));

        when(agentDetailRepository.findByCustomerId(1L)).thenReturn(agentDetail);

        CustomerAuth customerAuth = CustomerAuth.builder().customerId(1L).build();

        ResponseDTO expectedResponse = new ResponseDTO();
        expectedResponse.setStatusCode(ResponseCodeConstant.AGENT_BULK_UPDATE_SUCCESS);

        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_BULK_UPDATE_SUCCESS)).thenReturn(expectedResponse);

        activateAgentService.bulkActivateAgents(request, model);

        verify(agentDetailRepository).findByCustomerId(1L);
        verify(customerAuthRepository).update(
            Collections.singletonMap(ApplicationConstants.IS_ENABLED, true),
            customerAuth
        );
        verify(responseDTOBuilder).build(ResponseCodeConstant.AGENT_BULK_UPDATE_SUCCESS);
    }

    @Test
    void bulkActivateAgents_EmptyUserList() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        BulkActivateAgents model = new BulkActivateAgents();

        ResponseDTO expectedResponse = new ResponseDTO();
        expectedResponse.setStatusCode(ResponseCodeConstant.EMPTY_USER_LIST);

        when(responseDTOBuilder.build(ResponseCodeConstant.EMPTY_USER_LIST)).thenReturn(expectedResponse);

        activateAgentService.bulkActivateAgents(request, model);

        verify(responseDTOBuilder).build(ResponseCodeConstant.EMPTY_USER_LIST);
    }

    @Test
    void bulkActivateAgents_Exception() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        BulkActivateAgents model = new BulkActivateAgents();
        model.setUserIds(new int[]{1, 2, 3});

        when(agentDetailRepository.findByCustomerId(1L)).thenThrow(new RuntimeException("Some error occurred"));

        ResponseDTO expectedResponse = new ResponseDTO();
        expectedResponse.setStatusCode(ResponseCodeConstant.FAILURE_CODE);

        when(responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE)).thenReturn(expectedResponse);

        activateAgentService.bulkActivateAgents(request, model);

        verify(responseDTOBuilder).build(ResponseCodeConstant.FAILURE_CODE);
    }

    // Add more test methods for other methods in ActivateAgentServiceImpl

}