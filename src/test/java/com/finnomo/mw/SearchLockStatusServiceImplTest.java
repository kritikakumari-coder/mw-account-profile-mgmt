package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchLockStatusDTO;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
import com.finnomo.mw.repo.LockStatusMappingRespository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.service.SearchLockStatusServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;

class SearchLockStatusServiceImplTest {

    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private CustomerKycRepository customerKycRepository;
    @Mock
    private ResponseDTOBuilder responseDtoBuilder;
    @Mock
    private LockStatusMappingRespository lockStatusMappingRespository;
    @Mock
    private CustomerAuthRepository customerAuthRepository;
    @Mock
    private UserDetailRepository userDetailRepository;
    @Mock
    private AgentDetailRepository agentDetailRepository;
    @Mock
    private CustomerWalletRepository customerWalletRepository;
    @Mock
    private LockingGridRepository lockingGridRepository;

    @InjectMocks
    private SearchLockStatusServiceImpl searchLockStatusService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void searchUserLockStatus_WithValidCustomerId_ShouldReturnSuccessResponse() {
        // Arrange
        HttpServletRequest request = mock(HttpServletRequest.class);
        SearchLockStatusDTO searchLockStatusDto = new SearchLockStatusDTO();
        searchLockStatusDto.setCustomerId("12345");

        // Mock the dependencies
        when(customerProfileRepository.findByCustomerId("12345")).thenReturn(new CustomerProfile());
        when(responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, new SearchLockStatusDTO()))
                .thenReturn(new ResponseDTO());

        // Act
        ResponseDTO response = searchLockStatusService.searchUserLockStatus(request, searchLockStatusDto);

        // Assert
        assertEquals(ResponseCodeConstant.SUCCESS_CODE, response.getStatusCode());
    }

    @Test
    void searchUserLockStatus_WithInvalidRequest_ShouldReturnInvalidRequestResponse() {
        // Arrange
        HttpServletRequest request = mock(HttpServletRequest.class);
        SearchLockStatusDTO searchLockStatusDto = new SearchLockStatusDTO();

        // Act
        ResponseDTO response = searchLockStatusService.searchUserLockStatus(request, searchLockStatusDto);

        // Assert
        assertEquals(ResponseCodeConstant.INVALID_REQUEST_CODE, response.getStatusCode());
    }

    // Add more test cases for different scenarios

}