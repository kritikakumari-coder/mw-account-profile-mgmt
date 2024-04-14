package com.finnomo.mw;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.GetCustomerHistoryDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.service.impl.CustomerHistoryServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.WebClientUtility;

class CustomerHistoryServiceImplTest {

    @InjectMocks
    private CustomerHistoryServiceImpl customerHistoryService;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @Mock
    private LockingGridRepository lockGridRepository;

    @Mock
    private CustomerKycRepository customerKycRepository;

    @Mock
    private WebClientUtility webClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findFirstProfileByMobile_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Long requestId = 1L;
        String mobile = "1234567890";

        UserType userType = UserType.CUSTOMER;
        UserSubType userSubType = UserSubType.SELF;

        CustomerProfile profile = new CustomerProfile();
        profile.setMobile(mobile);
        profile.setUserType(userType);
        profile.setUserSubType(userSubType);

        when(customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType(mobile, userType, userSubType))
                .thenReturn(profile);

        ResponseDTO expectedResponse = new ResponseDTO();
        expectedResponse.setStatusCode(ResponseCodeConstant.SUCCESS_CODE);
        expectedResponse.setData(profile);

        when(responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, profile)).thenReturn(expectedResponse);

        customerHistoryService.findFirstProfileByMobile(requestId, mobile);

        verify(responseDTOBuilder).build(ResponseCodeConstant.SUCCESS_CODE, profile);
    }

    @Test
    void getCustomerByAgent_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Long agentId = 2L;

        GetCustomerHistoryDTO searchDto = new GetCustomerHistoryDTO();
        searchDto.setSearchText("John");

        ResponseDTO response = new ResponseDTO();
        response.setStatusCode(ResponseCodeConstant.SUCCESS_CODE);

        when(customerProfileRepository.findFirstByAgentIdAndSearchText(agentId, searchDto.getSearchText(), null))
                .thenReturn(response);

        customerHistoryService.getCustomerByAgent(request, searchDto, null, "api");

        verify(customerProfileRepository).findFirstByAgentIdAndSearchText(agentId, searchDto.getSearchText(), null);
    }

    // Add more test methods for other methods in CustomerHistoryServiceImpl

}