package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.service.QCBServiceImpl;
import com.finnomo.mw.service.RegulatoryService;
import com.finnomo.mw.service.UserServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private QCBServiceImpl qcbService;

    @Mock
    private RegulatoryService regulatoryService;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void deregisterAtQcb_Success() {
        String api = "example-api";
        Long requestId = 12345L;
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerId(67890L);
        ModuleName moduleName = ModuleName.REGISTRATION;

        RegulatoryRequest qcbRegistrationRequestDetails = new RegulatoryRequest();
        qcbRegistrationRequestDetails.setStatus(ThirdPartyStatus.SUCCESS);

        RegulatoryRequest qcbDetails = new RegulatoryRequest();
        qcbDetails.setId(1L);

        when(regulatoryService.getQcbRegistrationRequestDetails(profile.getCustomerId()))
                .thenReturn(qcbRegistrationRequestDetails);
        when(regulatoryService.recordQcbRequestDetails(requestId, moduleName.name(), ActionType.DE_REGISTRATION,
                profile.getCustomerId(), null, null)).thenReturn(qcbDetails);
        when(qcbService.closeCustomerAtQcb(qcbDetails, profile)).thenReturn(true);
        when(responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE)).thenReturn(new ResponseDTO());

        ResponseDTO response = userService.deregisterAtQcb(api, requestId, profile, moduleName);

        assertEquals(ResponseCodeConstant.SUCCESS_CODE, response.getStatusCode());
    }

    @Test
    void deregisterAtQcb_NotRegisteredOnQcb() {
        String api = "example-api";
        Long requestId = 12345L;
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerId(67890L);
        ModuleName moduleName = ModuleName.REGISTRATION;

        RegulatoryRequest qcbRegistrationRequestDetails = null;

        when(regulatoryService.getQcbRegistrationRequestDetails(profile.getCustomerId()))
                .thenReturn(qcbRegistrationRequestDetails);
        when(responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE)).thenReturn(new ResponseDTO());

        ResponseDTO response = userService.deregisterAtQcb(api, requestId, profile, moduleName);

        assertEquals(ResponseCodeConstant.SUCCESS_CODE, response.getStatusCode());
    }
}