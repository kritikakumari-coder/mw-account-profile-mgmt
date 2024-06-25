package com.finnomo.mw.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.*;
import com.finnomo.mw.repo.*;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentUpdateReqDTO;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.ResponseDTOBuilder;

import java.util.*;


public class AgentUpdateServiceImplTest {

    @InjectMocks
    private AgentUpdateServiceImpl agentUpdateService;

    @Mock
    private CustomerProfileRepository customerProfileRepo;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @Mock
    private AgentDetailRepository agentDetailRepository;

    @Mock
    private UserDetailRepository userDetailRepository;

    @Mock
    private OrganizationDetailsRepository organizationDetailsRepository;

    @Mock
    private TicketDetailsRepository ticketDetailsRepo;

    @Mock
    private HttpServletRequest request;

    @Mock
    private CustomerAuthRepository customerAuthRepository;

    @Mock
    private EngagementMasterService engagementMasterService;

    @Mock
    private ResponseDTO responseDTO;
    private AgentDetail agentDetail;
    private CustomerProfile customerProfile;
    private UserDetail userDetail;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        agentDetail = new AgentDetail();
        agentDetail.setAgentDetailId(12345L);
        agentDetail.setCustomerId(654321L);
        agentDetail.setEmail("jj@yopmail.com");
        agentDetail.setMobile("999999");
        agentDetail.setOrganizationId("178647862");

        customerProfile= new CustomerProfile();
        customerProfile.setCustomerId(654321L);
        customerProfile.setMobile("999999");
        customerProfile.setEmail("jj@yopmail.com");

        userDetail=UserDetail.builder().customerId(654321L).email("jj@yopmail.com").build();
        userDetail.setUserDetailId(1L);

    }

    @Test
    public void testUpdateAgent_Success() {
        AgentUpdateReqDTO agentUpdateReqDTO=AgentUpdateReqDTO.builder().agentId(12345L)
                .mobile("999999").customerId("654321").build();
        when(agentDetailRepository.findByAgentId(12345L)).thenReturn(agentDetail);
        when(customerProfileRepo.findByCustomerIdAndUserType(654321L, UserType.STORE)).thenReturn(customerProfile);
        when(userDetailRepository.findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(agentDetail.getCustomerId(), agentDetail.getMobile(),agentDetail.getEmail())).thenReturn(userDetail);
         responseDTO= ResponseDTO.builder().statusCode(ResponseCodeConstant.FAILURE_CODE).build();
        when(responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE)).thenReturn(responseDTO);

        Map<String, Object> updateParamMap = new HashMap<>();
        updateParamMap.put(ApplicationConstants.AGENT_LEVEL, agentDetail.getAgentLevel());
        updateParamMap.put(ApplicationConstants.AGENT_ROLE, agentDetail.getAgentRole());
        updateParamMap.put(ApplicationConstants.AGENT_NAME, agentDetail.getAgentName());
        updateParamMap.put(ApplicationConstants.EMAIL, agentDetail.getEmail());
        updateParamMap.put(ApplicationConstants.AGENT_NAME, agentDetail.getAgentName());
        updateParamMap.put(ApplicationConstants.MOBILE, agentDetail.getMobile());
        updateParamMap.put(ApplicationConstants.AGENT_ADDITIONAL_NAME, agentDetail.getAdditionalName());
        updateParamMap.put(ApplicationConstants.STORE_ID, agentDetail.getStoreId());
        updateParamMap.put(ApplicationConstants.CREATED_BY, agentDetail.getCreatedBy());
        updateParamMap.put(ApplicationConstants.ECR_AGENT_NAME, agentDetail.getEcrAgentName());
        updateParamMap.put(ApplicationConstants.ID_TYPE, agentDetail.getIdType());
        updateParamMap.put(ApplicationConstants.ID_NUMBER, agentDetail.getIdNumber());
        ResponseDTO responseDTO1= ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
        when(agentDetailRepository.updateAgentProfile(agentDetail.getAgentDetailId().toString(),updateParamMap)).thenReturn(responseDTO1);
        ResponseDTO responseDTO2= ResponseDTO.builder().statusCode(ResponseCodeConstant.AGENT_UPDATE_SUCCESS).build();
        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS,new Object[] {agentDetail.getAgentName()})).thenReturn(responseDTO2);
        ResponseDTO result = agentUpdateService.updateAgent(request, agentUpdateReqDTO);

        assertEquals(ResponseCodeConstant.AGENT_UPDATE_SUCCESS, result.getStatusCode());
    }

    @Test
    public void testUpdateAgent_AgentIdNotPresent() {
        AgentUpdateReqDTO agentUpdateReqDTO=AgentUpdateReqDTO.builder().agentId(null)
                .mobile("999999").customerId("654321").build();
        responseDTO=ResponseDTO.builder().statusCode(ResponseCodeConstant.AGENT_ID_NOT_PRESENT).build();

        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT)).thenReturn(responseDTO);

        ResponseDTO result = agentUpdateService.updateAgent(request, agentUpdateReqDTO);

        assertEquals(ResponseCodeConstant.AGENT_ID_NOT_PRESENT, result.getStatusCode());
    }


    @Test
    void testdeleteAgent_AgentIdNotPresent() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        DeleteBOAgentDTO deleteBOAgentDTO = new DeleteBOAgentDTO();
        List<String> agentIds = new ArrayList<>();
        deleteBOAgentDTO.setAgentIds(agentIds);
        ResponseDTO responseDTO1=ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_DATA_FOUND_CODE).build();
        when(responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE)).thenReturn(responseDTO1);
        ResponseDTO responseDTO = agentUpdateService.deleteAgent(request, deleteBOAgentDTO);
        
        assertEquals(ResponseCodeConstant.NO_DATA_FOUND_CODE, responseDTO.getStatusCode());

    }

    @Test
    public void testUpdateAgent_ProfileNotFound() {
        AgentUpdateReqDTO agentUpdateReqDTO=AgentUpdateReqDTO.builder().agentId(12345L)
                .mobile("999999").customerId("654321").build();
        when(agentDetailRepository.findByAgentId(agentDetail.getAgentDetailId())).thenReturn(null);
        responseDTO=ResponseDTO.builder().statusCode(ResponseCodeConstant.AGENT_ID_NOT_PRESENT).build();
        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT)).thenReturn(responseDTO);

        ResponseDTO result = agentUpdateService.updateAgent(request, agentUpdateReqDTO);

        assertEquals(responseDTO.getStatusCode(), result.getStatusCode());
    }

    @Test
    public void testUpdateAgent_ProfileNotFound1() {
        AgentUpdateReqDTO agentUpdateReqDTO=AgentUpdateReqDTO.builder().agentId(12345L)
                .mobile("999999").customerId("654321").storeId(3306L).build();
        when(agentDetailRepository.findByAgentId(agentDetail.getAgentDetailId())).thenReturn(null);
        responseDTO=ResponseDTO.builder().statusCode(ResponseCodeConstant.AGENT_ID_NOT_PRESENT).build();
        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT)).thenReturn(responseDTO);

        ResponseDTO result = agentUpdateService.updateAgent(request, agentUpdateReqDTO);

        assertEquals(responseDTO.getStatusCode(), result.getStatusCode());
    }

    @Test
    public void testDeleteAgent_AgentNotFound() {
        DeleteBOAgentDTO deleteBOAgentDTO = new DeleteBOAgentDTO();
        List<String> agentIds = new ArrayList<>();
        agentIds.add("12345");
        deleteBOAgentDTO.setAgentIds(agentIds);
        AgentDetail agentDetail = null;
        ResponseDTO responseDTO1=ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_DATA_FOUND_CODE).build();
        when(agentDetailRepository.findByAgentId(Long.valueOf("12345"))).thenReturn(agentDetail);
        when(responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE)).thenReturn(responseDTO1);
        ResponseDTO result = agentUpdateService.deleteAgent(request, deleteBOAgentDTO);
        assertEquals(result.getStatusCode(),ResponseCodeConstant.NO_DATA_FOUND_CODE);
    }

    @Test
    void testdeleteAgent_adminAgent() {
        DeleteBOAgentDTO deleteBOAgentDTO = new DeleteBOAgentDTO();
        List<String> agentIds = new ArrayList<>();
        agentIds.add("12345");
        deleteBOAgentDTO.setAgentIds(agentIds);
        AgentDetail agentDetail = AgentDetail.builder().agentCode("12345").customerId(654321L).agentName("Jacky")
                .mobile("999999").organizationId("178647862").build();
        OrganizationDetails organizationDetails=OrganizationDetails.builder().orgId(178647862L).build();
        ResponseDTO responseDTO1=ResponseDTO.builder().statusCode(ResponseCodeConstant.CANNOT_DELETE_ADMIN_AGENT).build();
        when(agentDetailRepository.findByAgentId(Long.valueOf("12345"))).thenReturn(agentDetail);
        when(organizationDetailsRepository.findByOrgIdAndAgentMobile(654321L, "999999")).thenReturn(organizationDetails);
        when(responseDTOBuilder.build(ResponseCodeConstant.CANNOT_DELETE_ADMIN_AGENT)).thenReturn(responseDTO1);
        ResponseDTO responseDTO = agentUpdateService.deleteAgent(request, deleteBOAgentDTO);
        assertEquals(responseDTO.getStatusCode(),ResponseCodeConstant.CANNOT_DELETE_ADMIN_AGENT);

    }

    @Test
    void testdeleteAgent_success() {
        DeleteBOAgentDTO deleteBOAgentDTO = new DeleteBOAgentDTO();
        List<String> agentIds = new ArrayList<>();
        agentIds.add("12345");
        deleteBOAgentDTO.setAgentIds(agentIds);
        AgentDetail agentDetail = AgentDetail.builder().agentCode("12345").customerId(654321L).agentName("Jacky")
                .mobile("999999").organizationId("178647862").build();
        OrganizationDetails organizationDetails=OrganizationDetails.builder().build();
        SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
                .categoryType("ALL")
                .ticketStatus(ApplicationConstants.PENDING_STATUS).techUserId(agentDetail.getAgentDetailId()).build();
        TicketDetailsModel ticketDetailsModel=TicketDetailsModel.builder().ticketId(123456789L)
                .ticketCategoryId(232323L).ticketStatus(TicketStatus.PENDING).techuserId(agentDetail.getAgentDetailId()+"").build();
        List<TicketDetailsModel> ticketDetailsModelList=new ArrayList<>();
        ticketDetailsModelList.add(ticketDetailsModel);

        UserDetail userDetail=UserDetail.builder().customerId(654321L).email("jj@yopmail.com").build();
        userDetail.setUserDetailId(1L);
        ResponseDTO responseDTO1=ResponseDTO.builder().statusCode(ResponseCodeConstant.AGENT_UPDATE_SUCCESS).build();
        when(agentDetailRepository.findByAgentId(Long.valueOf("12345"))).thenReturn(agentDetail);
        when(organizationDetailsRepository.findByOrgIdAndAgentMobile(654321L, "999999")).thenReturn(null);
        when(responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS,new Object[] {agentDetail!= null ? agentDetail.getAgentName() : null})).thenReturn(responseDTO1);
        when(ticketDetailsRepo.searchTickets(searchTicketDto)).thenReturn(ticketDetailsModelList);
        when(userDetailRepository.findByCustomerIdAndEmailIgnoreCase(654321L,"jj@yopmail.com")).thenReturn(userDetail);

        when(userDetailRepository.findByCustomerIdAndEmailIgnoreCase(agentDetail.getCustomerId(), agentDetail.getEmail()))
                .thenReturn(userDetail);

        // Mock customer auth repository
        CustomerAuth auth = new CustomerAuth();
        auth.setUserDetailId(1L);
        when(customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId())).thenReturn(auth);
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setStatusCode(ResponseCodeConstant.SUCCESS_CODE);
        Map<String, Object> updateParamMap = new HashMap<>();
        updateParamMap.put(ApplicationConstants.IS_DELETED, Boolean.TRUE);
        when(agentDetailRepository.updateAgentProfile(String.valueOf(agentDetail.getAgentDetailId()), updateParamMap))
                .thenReturn(responseDTO);

        ResponseDTO responseDTOResult = agentUpdateService.deleteAgent(request, deleteBOAgentDTO);
        assertEquals(responseDTOResult.getStatusCode(),ResponseCodeConstant.AGENT_UPDATE_SUCCESS);

    }
//    @Test
//    public void testDeleteAgent_success() {
//        // Mock user detail repository
//
//        // Mock agent detail repository
//        ResponseDTO responseDTO = new ResponseDTO();
//        when(agentDetailRepository.updateAgentProfile(String.valueOf(agentDetail.getAgentDetailId()), anyMap()))
//                .thenReturn(responseDTO);
//
//        // Call the method under test
//        ResponseDTO result = agentService.deleteAgent(agentDetail);
//
//        // Verify the interactions
//        verify(userDetailRepository).findByCustomerIdAndEmailIgnoreCase(agentDetail.getCustomerId(), agentDetail.getEmail());
//        verify(userDetailRepository).save(userDetail);
//        verify(customerAuthRepository).findByUserDetailId(userDetail.getUserDetailId());
//        verify(customerAuthRepository).save(auth);
//        verify(agentDetailRepository).updateAgentProfile(String.valueOf(agentDetail.getAgentDetailId()), anyMap());
//
//        // Assert the result
//        assertEquals(responseDTO, result);
//    }
//
//    @Test
//    public void testDeleteAgent_exception() {
//        // Mock user detail repository to throw an exception
//        when(userDetailRepository.findByCustomerIdAndEmailIgnoreCase(agentDetail.getCustomerId(), agentDetail.getEmail()))
//                .thenThrow(new RuntimeException("Error fetching user detail"));
//
//        // Call the method under test
//        ResponseDTO result = agentService.deleteAgent(agentDetail);
//
//        // Verify the interactions
//        verify(userDetailRepository).findByCustomerIdAndEmailIgnoreCase(agentDetail.getCustomerId(), agentDetail.getEmail());
//        verify(responseDTOBuilder).build(ResponseCodeConstant.FAILURE_CODE);
//
//        // Assert the result
//        assertEquals(ResponseCodeConstant.FAILURE_CODE, result.getCode());
//    }

}