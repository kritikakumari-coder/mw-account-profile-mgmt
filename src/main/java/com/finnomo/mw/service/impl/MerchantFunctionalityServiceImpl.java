package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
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
import com.finnomo.mw.dto.CreateTicketResponseDTO;
import com.finnomo.mw.dto.MerchantFunctionalityMapDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.MerchantFunctionality;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.MerchantFunctionalityRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.service.MerchantFunctionalityService;
import com.finnomo.mw.service.TicketService;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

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
	private TicketService ticketService;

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
                    new Object[] { BORequestType.MERCHANT_FUNCTIONALITY.name(),
                            String.valueOf(tickets.get(0).getTicketId()) });
        }
        log.info("No pending ticket for {} for {}", orgId, BORequestType.MERCHANT_FUNCTIONALITY.name());

        log.info("creating ticket");
        AgentDetail agentDetail = null;
        if (Channel.WEB.equals(Utility.getChannel(request))) {
            Long webAgentId = Utility.getAgentId(request);
            if (webAgentId != null) {
                agentDetail = agentDetailRepository.findByAgentId(webAgentId);
            }
        }
        CreateTicketResponseDTO ticketResponse = ticketService.createTicket(
                request,
                agentDetail,
                "CUST",
                BORequestType.MERCHANT_FUNCTIONALITY,
                "QATARI",
                functionalities,
                null,
                ApplicationConstants.MERCHANT_FUN_MODIDICATION_MODULE,
                Boolean.FALSE,
                String.valueOf(orgId),
                "Organization Account");
        if (ticketResponse == null || ticketResponse.getTicketId() == null) {
            return responseDTOBuilder.build(ResponseCodeConstant.ERROR_CREATION_AT_TICKETING_SYSTEM);
        }
        log.info("TicketId generated is: {}", ticketResponse.getTicketId());
        if (Boolean.TRUE.equals(ticketResponse.getIsAutoApproved())) {
            log.info("Auto-approved ticket, updating functionalities in DB for orgId: {}", orgId);
            merchantFunctionalityRepository.deleteByOrgId(orgId);
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            List<MerchantFunctionality> toSaveList = new java.util.ArrayList<>(functionalities.size());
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
            log.info("Functionalities updated for orgId: {} due to auto-approval", orgId);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
        }
        return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE,
                new Object[] { ticketResponse.getTicketId() });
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
        MerchantFunctionalityMapDTO dto = MerchantFunctionalityMapDTO.builder()
        		.functionalities(result)
        		.build();
        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, dto);
    }
}
