package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CreateTicketResponseDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.MerchantFunctionality;
import com.finnomo.mw.model.MerchantFunctionalityCatalogue;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.MerchantFunctionalityCatalogueRepository;
import com.finnomo.mw.repo.MerchantFunctionalityRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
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
    private OrganizationDetailsRepository organizationDetailsRepository;

    @Autowired
    private MerchantFunctionalityCatalogueRepository functionalityCatalogueRepository;

    @Autowired
    private TicketService ticketService;

    @Override
    @Transactional
    public ResponseDTO updateMerchantFunctionality(HttpServletRequest request, Long orgId,
            List<MerchantFunctionality> functionalities) {
        log.info("updateMerchantFunctionality() started at: {} for orgId: {}, payload: {}", LocalDateTime.now(), orgId,
                functionalities);
        if (orgId == null || CollectionUtils.isEmpty(functionalities)) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        ResponseDTO validateRequestResp = validateRequest(orgId, functionalities);
        log.info("validateRequestResp: {}", validateRequestResp);
        if (ResponseCodeConstant.SUCCESS_CODE != validateRequestResp.getStatusCode()) {
            return validateRequestResp;
        }
        log.info("validateRequest completed successfully, going to validate agentDetail");
        Long agentId = Utility.getAgentId(request);
        if (agentId == null) {
            log.error("agentId not found.");
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
        if (agentDetail == null) {
            log.error("agentDetail not found for agentId: {}", agentId);
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        log.info("going to create ticket for orgId: {}", orgId);
        CreateTicketResponseDTO ticketResponse = ticketService.createTicket(
                request,
                agentDetail,
                "CUST",
                BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION,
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
            return updateFunctionalities(orgId, functionalities, agentId);
        }
        return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE,
                new Object[] { ticketResponse.getTicketId() });
    }

    @Override
    public ResponseDTO updateFunctionalities(Long orgId, List<MerchantFunctionality> functionalities, Long agentId) {
        log.info("updateMerchantFunctionality() started at: {} for orgId: {}, agentId: {}, request: {}", LocalDateTime.now(), orgId, agentId, functionalities);
        try {
            log.info("deleting existing functionalities for orgId: {}", orgId);
            int deleted = merchantFunctionalityRepository.deleteByOrgId(orgId);
            log.info("deleting existing functionalities for orgId: {} completed, deleted: {}", orgId, deleted);
            functionalities.forEach(functionality -> {
                functionality.setOrgId(orgId);
                functionality.setUpdatedBy(agentId == null ? null : agentId.toString());
                functionality.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                functionality.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
            });
            merchantFunctionalityRepository.saveAll(functionalities);
            log.info("Functionalities updated for orgId: {} due to auto-approval", orgId);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
        } catch (Exception e) {
            log.error("Exception occurred while updating functionalities for orgId: {} : EXCEPTION : {}",
                    orgId, ExceptionUtils.getStackTrace(e));
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }

    private ResponseDTO validateRequest(Long orgId, List<MerchantFunctionality> functionalities) {
        try {
            OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(orgId);
            if (orgDetails == null) {
                log.error("orgDetails not found for orgId: {}", orgId);
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
            }
        log.info("checking for pending ticket");
        SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
                    .ticketCategory(BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION.name()).categoryType("ALL")
                .ticketStatus(ApplicationConstants.PENDING_STATUS).customerId(orgId).build();
        List<TicketDetailsModel> tickets = ticketDetailsRepository.searchTickets(searchTicketDto);
        if (!CollectionUtils.isEmpty(tickets)) {
            log.info("Pending ticket already found in system with ticketId: {}", tickets.get(0).getTicketId());
                return responseDTOBuilder.build(ResponseCodeConstant.TICKET_ALREADY_PRESENT,
                        new Object[] { BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION.name(),
                                String.valueOf(tickets.get(0).getTicketId()) });
        }
        log.info("No pending ticket for {} for {}", orgId, BORequestType.MERCHANT_FUNCTIONALITY.name());
            List<MerchantFunctionalityCatalogue> catalogue = functionalityCatalogueRepository.findAllByIsEnabledTrue();
            if (CollectionUtils.isEmpty(catalogue)) {
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
            }
            List<String> enabledCatalogueFunctionalityList = catalogue.stream()
                    .map(MerchantFunctionalityCatalogue::getFunctionality)
                    .collect(Collectors.toList());
            log.info("enabledCatalogueFunctionalityList: {}", enabledCatalogueFunctionalityList);

            for (MerchantFunctionality requestedFunctionality : functionalities) {
                if (!enabledCatalogueFunctionalityList.contains(requestedFunctionality.getFunctionality())) {
                    log.info("functionality: {} is not enabled in catalogue",
                            requestedFunctionality.getFunctionality());
                    return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
                }
            }
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
        } catch (Exception e) {
            log.error("Exception occurred while validating request for orgId: {} : EXCEPTION : {}",
                    orgId, ExceptionUtils.getStackTrace(e));
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }

    @Override
    public ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId) {
        log.info("fetchMerchantFunctionality() started at: {} with request: {}", LocalDateTime.now(), orgId);
        if (orgId == null) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        try {
            OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(orgId);
            log.info("orgDetails: {}", orgDetails);
            if (orgDetails == null) {
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
            }

            List<MerchantFunctionalityCatalogue> catalogue = functionalityCatalogueRepository.findAllByIsEnabledTrue();
            log.info("catalogue list fetched: {}", catalogue.size());
            if (CollectionUtils.isEmpty(catalogue)) {
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
            }

            List<String> enabledCatalogueFunctionalityList = catalogue.stream()
                    .map(MerchantFunctionalityCatalogue::getFunctionality)
                    .collect(Collectors.toList());
            log.info("catalogue enabledFunctionalityList: {}", enabledCatalogueFunctionalityList);

            log.info("going to fetch merchant functionalities for orgId: {}", orgId);
            List<MerchantFunctionality> merchantFunctionalities = merchantFunctionalityRepository
                    .findByOrgIdAndFunctionalityIn(orgId, enabledCatalogueFunctionalityList);

            final Set<String> orgEnabledFunctionalitySet = new HashSet<>();
            if (!CollectionUtils.isEmpty(merchantFunctionalities)) {
                log.info("merchantFunctionalities for orgId: {} found: {}", orgId, merchantFunctionalities.size());
                orgEnabledFunctionalitySet.addAll(
                        merchantFunctionalities.stream()
                                .map(MerchantFunctionality::getFunctionality)
                                .collect(Collectors.toSet()));
                log.info("orgEnabledFunctionalityList: {}", orgEnabledFunctionalitySet);
            }
            catalogue.forEach(func -> func.setIsEnabled(orgEnabledFunctionalitySet.contains(func.getFunctionality())));
            // Sort catalogue alphabetically by functionality
            catalogue.sort(Comparator.comparing(MerchantFunctionalityCatalogue::getFunctionality, String::compareToIgnoreCase));
            HashMap<String, Object> responseMap = new HashMap<>();
            responseMap.put("functionalities", catalogue);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap);
        } catch (Exception e) {
            log.error("Exception occurred while fetching merchant functionality for orgId: {} : EXCEPTION : {}",
                    orgId, ExceptionUtils.getStackTrace(e));
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }

    @Override
    public ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId, String channel) {
        log.info("fetchMerchantFunctionality() started at: {} with orgId: {} and channel: {}", LocalDateTime.now(), orgId, channel);
        if (orgId == null || channel == null) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        try {
            OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(orgId);
            log.info("orgDetails: {}", orgDetails);
            if (orgDetails == null) {
                return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
            }
            List<MerchantFunctionality> merchantFunctionalities = merchantFunctionalityRepository.findByOrgIdAndChannel(orgId, channel);
            log.info("merchantFunctionalities for orgId: {} and channel: {} found: {}", orgId, channel, merchantFunctionalities.size());
            if (CollectionUtils.isEmpty(merchantFunctionalities)) {
                return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
            }
            HashMap<String, List<String>> responseMap = new HashMap<>();
            responseMap.put("functionalities", merchantFunctionalities. stream().map(MerchantFunctionality::getFunctionality).collect(Collectors.toList()));
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap);
        } catch (Exception e) {
            log.error("Exception occurred while fetching merchant functionality for orgId: {} and channel: {} : EXCEPTION : {}",
                    orgId, channel, ExceptionUtils.getStackTrace(e));
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }
}
