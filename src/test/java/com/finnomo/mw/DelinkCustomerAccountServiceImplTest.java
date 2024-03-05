package com.finnomo.mw;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.service.DelinkCustomerAccountServiceImpl;
import com.finnomo.mw.util.CustomHttpServletRequest;
import com.finnomo.mw.util.ResponseDTOBuilder;

class DelinkCustomerAccountServiceImplTest {

    @InjectMocks
    private DelinkCustomerAccountServiceImpl delinkCustomerAccountService;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void delinkCustomerAccount_ValidRequest_Success() {
        HttpServletRequest request = new CustomHttpServletRequest();
        DelinkRequestDTO delinkRequestDTO = new DelinkRequestDTO();
        delinkRequestDTO.setMobile("1234567890");
        delinkRequestDTO.setResidentId("ABC123");
        delinkRequestDTO.setApproveStatus(ApprovalStatus.APPROVED);
        delinkRequestDTO.setChannel(Channel.WEB);

        CustomerProfile profile = new CustomerProfile();
        profile.setMobile("1234567890");
        profile.setResidentId("XYZ789");

        when(customerProfileRepository.findByMobile(delinkRequestDTO.getMobile())).thenReturn(profile);
        when(responseDTOBuilder.build(any())).thenReturn(new ResponseDTO());

        delinkCustomerAccountService.delinkCustomerAccount(request, delinkRequestDTO, "API");

        verify(customerProfileRepository).findByMobile(delinkRequestDTO.getMobile());
        verify(responseDTOBuilder).build(any());
    }
}