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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.BOUserType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.service.MakerCheckerService;
import com.finnomo.mw.util.Utility;

public class MakerCheckerServiceTest {

    @InjectMocks
    private MakerCheckerService makerCheckerService;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private AgentLevelDataRepository agentLevelDataRepository;

    @Mock
    private AgentDetailRepository agentDetailRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateAgentLevelData() {
        // Arrange
        ClaimAccountDTO claimAccountDTO = new ClaimAccountDTO();
        claimAccountDTO.setApproveComment("Test Comment");
        claimAccountDTO.setApproveReason("Test Reason");
        claimAccountDTO.setApproveStatus(ApprovalStatus.SUCCESS);

        String agentId = "123";
        BOUserType userType = BOUserType.CHECKER;

        AgentDetail agentDetail = new AgentDetail();
        agentDetail.setAgentName("Test Agent");

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest())
                .thenReturn(request);
        when(Utility.getUserType(request)).thenReturn(UserType.CUSTOMER);
        when(Utility.getUserSubType(request)).thenReturn(UserSubType.SELF);

        CustomerProfile profileInstance = new CustomerProfile();
        profileInstance.setCustomerId(1L);
        profileInstance.setCustomerProfileId(1L);
        when(customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType("1234567890", UserType.CUSTOMER, UserSubType.SELF))
                .thenReturn(profileInstance);

        when(agentDetailRepository.findByAgentId(Long.valueOf(agentId))).thenReturn(agentDetail);

        // Act
        AgentLevelDataDTO result = makerCheckerService.createAgentLevelData(claimAccountDTO, agentId, userType);

        // Assert
        assertEquals(BORequestType.CLAIM_ACCOUNT, result.getModule());
        assertEquals("Test Comment", result.getL1ApproveComment());
        assertEquals("Test Reason", result.getL1ApproveReason());
        assertEquals(BOUserType.CHECKER.name(), result.getL1ApproveStatus());
        assertEquals(agentId, result.getL1AgentId());
        assertEquals("Test Agent", result.getL1AgentName());
        assertEquals(1L, result.getCustomerId());
        assertEquals("1", result.getRecordId());
    }

    @Test
    public void testCreateAgentLevelDataWithNullProfileInstance() {
        // Arrange
        ClaimAccountDTO claimAccountDTO = new ClaimAccountDTO();
        claimAccountDTO.setApproveComment("Test Comment");
        claimAccountDTO.setApproveReason("Test Reason");
        claimAccountDTO.setApproveStatus(ApprovalStatus.SUCCESS);

        String agentId = "123";
        BOUserType userType = BOUserType.CHECKER;

        AgentDetail agentDetail = new AgentDetail();
        agentDetail.setAgentName("Test Agent");

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest())
                .thenReturn(request);
        when(Utility.getUserType(request)).thenReturn(UserType.CUSTOMER);
        when(Utility.getUserSubType(request)).thenReturn(UserSubType.SELF);

        when(customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType("1234567890", UserType.CUSTOMER, UserSubType.SELF))
                .thenReturn(null);

        when(agentDetailRepository.findByAgentId(Long.valueOf(agentId))).thenReturn(agentDetail);

        // Act
        AgentLevelDataDTO result = makerCheckerService.createAgentLevelData(claimAccountDTO, agentId, userType);

        // Assert
        assertEquals(BORequestType.CLAIM_ACCOUNT, result.getModule());
        assertEquals("Test Comment", result.getL1ApproveComment());
        assertEquals("Test Reason", result.getL1ApproveReason());
        assertEquals(BOUserType.CHECKER.name(), result.getL1ApproveStatus());
        assertEquals(agentId, result.getL1AgentId());
        assertEquals("Test Agent", result.getL1AgentName());
        assertEquals(0L, result.getCustomerId());
        assertEquals(" ", result.getRecordId());
    }

    @Test
    public void testCreateAgentLevelDataWithDelinkRequestDTO() {
        // Arrange
        DelinkRequestDTO delinkRequestDTO = new DelinkRequestDTO();
        delinkRequestDTO.setApproveComment("Test Comment");
        delinkRequestDTO.setApproveStatus(ApprovalStatus.SUCCESS);

        String agentId = "123";
        BOUserType boUserType = BOUserType.CHECKER;
        String reason = "Test Reason";

        AgentDetail agentDetail = new AgentDetail();
        agentDetail.setAgentName("Test Agent");

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest())
                .thenReturn(request);
        when(Utility.getUserType(request)).thenReturn(UserType.CUSTOMER);
        when(Utility.getUserSubType(request)).thenReturn(UserSubType.SELF);

        CustomerProfile profileInstance = new CustomerProfile();
        profileInstance.setCustomerId(1L);
        profileInstance.setCustomerProfileId(1L);
        when(customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType("1234567890", UserType.CUSTOMER, UserSubType.SELF))
                .thenReturn(profileInstance);

        when(agentDetailRepository.findByAgentId(Long.valueOf(agentId))).thenReturn(agentDetail);

        // Act
        AgentLevelDataDTO result = makerCheckerService.createAgentLevelData(delinkRequestDTO, agentId, boUserType, reason);

        // Assert
        assertEquals(BORequestType.QUESTION_ANSWER, result.getModule());
        assertEquals("Test Comment", result.getL1ApproveComment());
        assertEquals(reason, result.getL1ApproveReason());
        assertEquals(BOUserType.CHECKER.name(), result.getL1ApproveStatus());
        assertEquals(agentId, result.getL1AgentId());
        assertEquals("Test Agent", result.getL1AgentName());
        assertEquals(1L, result.getCustomerId());
        assertEquals("1", result.getRecordId());
    }
}