package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.MerchantFunctionality;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.MerchantFunctionalityRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.service.MerchantFunctionalityService;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MerchantFunctionalityServiceImpl implements MerchantFunctionalityService {

    @Autowired
    private MerchantFunctionalityRepository merchantFunctionalityRepository;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

    @Autowired
    private TicketDetailsRepository ticketDetailsRepository;

    @Autowired
    private AgentDetailRepository agentDetailRepository;

    @Autowired
    private AgentAccessRightsRepo agentAccessRightsRepository;

    @Autowired
    private AgentLevelDataRepository agentLevelDataRepository;

    @Override
    @Transactional
    public ResponseDTO updateMerchantFunctionality(HttpServletRequest request, Long orgId,
            Map<String, Boolean> functionalities) {
        log.info("updateMerchantFunctionality() started at: {} for orgId: {}, payload: {}", LocalDateTime.now(), orgId,
                functionalities);
        Long agentId = Utility.getAgentId(request);
        log.info("agentId: {} for orgId: {}", agentId, orgId);
        if (orgId == null || functionalities == null || functionalities.isEmpty()) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }

        log.info("checking for pending ticket");
        SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
                .ticketCategory(BORequestType.MERCHANT_FUNCTIONALITY.name()).categoryType("ALL")
                .ticketStatus(ApplicationConstants.PENDING_STATUS).customerId(orgId).build();
        List<TicketDetailsModel> tickets = ticketDetailsRepository.searchTickets(searchTicketDto);
        if (!CollectionUtils.isEmpty(tickets)) {
            log.info("Pending ticket already found in system with ticketId: {}", tickets.get(0).getTicketId());
            throw new ValidationException(ResponseCodeConstant.TICKET_ALREADY_PRESENT,
                    new Object[] { BORequestType.MERCHANT_FUNCTIONALITY.name(), String.valueOf(tickets.get(0).getTicketId()) });
        }
        log.info("No pending ticket for {} for {}", orgId, BORequestType.MERCHANT_FUNCTIONALITY.name());

        log.info("creating ticket");
        SaveCistDTO cistDTO = createTicket(request,orgId, functionalities);
        SaveTicketResponse saveTicketResponse = ticketDetailsRepository.saveTicket(cistDTO);
        log.info("TicketId generated is:{},techUserId:{}", saveTicketResponse.getTicketId(),
                saveTicketResponse.getTechUserId());
        orgUpdateDto.setSaveTicketResponse(saveTicketResponse);
        validateCRExpiryUpdateRequest(orgUpdateDto, saveTicketResponse);
        if (Boolean.TRUE.equals(orgUpdateDto.getIsAutoApproved())) {
            log.info("performing action due to autoapproved case");
            return boRequest.performAction(request, orgUpdateDto);
        }

        return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE,
                new Object[] { String.valueOf(saveTicketResponse.getTicketId()) });

        // Replace-all semantics: delete existing rows for this org and insert provided
        // set
        log.info("deleting existing rows for orgId: {}", orgId);
        merchantFunctionalityRepository.deleteByOrgId(orgId);
        log.info("existing rows deleted for orgId: {}", orgId);

        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        List<MerchantFunctionality> toSaveList = new ArrayList<>(functionalities.size());
        for (Map.Entry<String, Boolean> entry : functionalities.entrySet()) {
            String functionality = entry.getKey();
            if (functionality == null) {
                continue;
            }
            Boolean isEnabled = entry.getValue();
            MerchantFunctionality toSave = MerchantFunctionality.builder()
                    .orgId(orgId)
                    .functionality(functionality)
                    .isEnabled(isEnabled)
                    .updatedBy(agentId == null ? null : agentId.toString())
                    .updatedAt(now)
                    .build();
            toSaveList.add(toSave);
        }
        merchantFunctionalityRepository.saveAll(toSaveList);

        log.info("updateMerchantFunctionality() completed at: {} for orgId: {}", LocalDateTime.now(), orgId);
        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
    }

    @Override
    public ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId) {
        log.info("fetchMerchantFunctionality() started at: {} with request: {}", LocalDateTime.now(), orgId);
        if (orgId == null) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        // existing for this org
        List<MerchantFunctionality> orgFunctionalityList = merchantFunctionalityRepository.findByOrgId(orgId);
        if (CollectionUtils.isEmpty(orgFunctionalityList)) {
            log.info("no data found for orgId: {}", orgId);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }
        log.info("orgFunctionalityList found with id: {} and size: {}", orgId, orgFunctionalityList.size());
        Map<String, Boolean> result = new HashMap<>();
        // include existing ones
        for (MerchantFunctionality mf : orgFunctionalityList) {
            result.put(mf.getFunctionality(), mf.getIsEnabled() == null ? false : mf.getIsEnabled());
        }
        log.info("fetchMerchantFunctionality() completed at: {} for orgId: {}", LocalDateTime.now(), orgId);
        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, result);
    }

    private SaveCistDTO createTicket(HttpServletRequest request, Long orgId, Map<String, Boolean> functionalities) {
        SaveCistDTO cistDTO = new SaveCistDTO();
        String module = ApplicationConstants.MERCHANT_FUN_MODIDICATION_MODULE;
        cistDTO.setTicketCategory(BORequestType.MERCHANT_FUNCTIONALITY.name());
        cistDTO.setRequestDescription("creating Merchant functionality update ticket");

        cistDTO.setCustomerId(String.valueOf(orgId));
        cistDTO.setRequesterUserType("CUST");
        cistDTO.setRequestSubject("Organization Account");
        cistDTO.setNationality("QATARI");
        cistDTO.setTicketData(Utility.createTicketData(functionalities));

        if (Channel.WEB.equals(Utility.getChannel(request))) {
            AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(BORequestType.MERCHANT_FUNCTIONALITY)
                    .customerId(orgId)
                    .recordId(String.valueOf(orgId)).build();
            log.info("updating Ticket as per Agent Role");
            updateTicketAsPerAgent(request, functionalities, cistDTO, agentLevelData, module);
            agentLevelData = agentLevelDataRepository.save(agentLevelData);
            cistDTO.setAgentLevelDataId(Utility.valueOf(agentLevelData.getAgentLevelId()));
        }

        return cistDTO;
    }

    protected void updateTicketAsPerAgent(HttpServletRequest request, OrgUpdateDto orgUpdateDto, SaveCistDTO cistDTO,
            AgentLevelDataDTO agentLevelData, String module) {
        Long agentId = Utility.getAgentId(request);
    ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_AGENT_ID);

    AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
    ValidatorUtility.isNotNull(agentDetail, ResponseCodeConstant.INVALID_AGENT_DETAILS);

    AgentAccessRights agentAccessRights = agentAccessRightsRepository
            .findByUserIdAndModuleIgnoreCase(String.valueOf(agentId), module);
    ValidatorUtility.isNotNull(agentAccessRights, ResponseCodeConstant.INVALID_AGENT_ACCESS_RIGHTS,
            new Object[] { agentId, module });
    log.info("access rights : {}",agentAccessRights);
    
    if (ApplicationConstants.NO_MC.equalsIgnoreCase(agentAccessRights.getMakerChecker())) {
        cistDTO.setRequesterUserType(ApplicationConstants.L2_USER_TYPE);
        cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
        cistDTO.setL2Status(ApplicationConstants.APPROVED_STATUS);
        cistDTO.setTicketStatus(ApplicationConstants.APPROVED_STATUS);
        orgUpdateDto.setIsAutoApproved(Boolean.TRUE);
        agentLevelData.setL1AgentId(String.valueOf(agentId));
        agentLevelData.setL1AgentName(agentDetail.getAgentName());
        agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
        agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));

        agentLevelData.setL2AgentId(String.valueOf(agentId));
        agentLevelData.setL2AgentName(agentDetail.getAgentName());
        agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
        agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));

    } else {
        cistDTO.setRequesterUserType(ApplicationConstants.L1_USER_TYPE);
        cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
        cistDTO.setL2Status(ApplicationConstants.PENDING_STATUS);
        orgUpdateDto.setIsAutoApproved(Boolean.FALSE);
        agentLevelData.setL1AgentId(String.valueOf(agentId));
        agentLevelData.setL1AgentName(agentDetail.getAgentName());
        agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
        agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
        agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
    }

}

}
