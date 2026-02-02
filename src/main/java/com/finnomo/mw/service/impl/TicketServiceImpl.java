package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.CreateTicketResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.BOUserType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.service.TicketService;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TicketServiceImpl implements TicketService {

	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;
	@Autowired
	private AgentLevelDataRepository agentLevelDataRepository;
	@Autowired
	private AgentAccessRightsRepo agentAccessRightsRepository;

	@Override
	public SaveTicketResponse saveTicket(SaveCistDTO saveCistDTO) {
		return ticketDetailsRepository.saveTicket(saveCistDTO);
	}
	
	@Override
	public CreateTicketResponseDTO createTicket(HttpServletRequest request, AgentDetail agentDetail, String requesterUserType,
			BORequestType ticketCategory, String nationality, Object ticketData, List<String> ticketImages, String module,
			Boolean isAutoApproved, String customerId, String requestSubject) {

		CreateTicketResponseDTO createTicketResponseDTO = CreateTicketResponseDTO.builder().build();
		try {
			SaveCistDTO cistDTO = new SaveCistDTO();
			cistDTO.setCustomerId(customerId);
			cistDTO.setRequesterUserType(requesterUserType);
			cistDTO.setTicketCategory(ticketCategory.name());
			cistDTO.setRequestSubject(requestSubject == null ? ticketCategory.name() : requestSubject);
			cistDTO.setRequestDescription(ticketCategory.name());
			cistDTO.setNationality(nationality);
			if (ticketData != null)
				cistDTO.setTicketData(Utility.createTicketData(ticketData));

			AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(ticketCategory)
					.customerId(Long.valueOf(customerId)).recordId(customerId).build();
			log.info("updating Ticket as per Agent Role");
			Channel channel = Utility.getChannel(request);
			log.info("channel : {} ", channel);
			if (channel == null) {
				log.info("invalid channel");
				return null;
			}
			if (Channel.WEB.equals(channel) && agentDetail == null) {
				log.info("agentDetail is required in case of WEB.");
				return null;
			}
			if (agentDetail == null) {
				log.info("request from APP");
				updateTicketForApp(createTicketResponseDTO, cistDTO, agentLevelData, module, isAutoApproved);
			} else
				updateTicketAsPerAgent(createTicketResponseDTO, agentDetail, cistDTO, agentLevelData, module);
			agentLevelData = agentLevelDataRepository.save(agentLevelData);
			cistDTO.setAgentLevelDataId(Utility.valueOf(agentLevelData.getAgentLevelId()));
			log.info("going to create ticket with cistDTO : {}", cistDTO);
			SaveTicketResponse saveTicketResponse = saveTicket(cistDTO);
			log.info("saveTicketResponse : {}", saveTicketResponse);
			if (saveTicketResponse == null || saveTicketResponse.getTicketId() == null) {
				log.info("issue in ticket creation.");
				return null;
			}
			createTicketResponseDTO.setTicketId(saveTicketResponse.getTicketId().toString());
		} catch (Exception e) {
			log.error("Exception in createTicket ", ExceptionUtils.getStackTrace(e));
			return null;
		}
		return createTicketResponseDTO;
	}

	private void updateTicketForApp(CreateTicketResponseDTO createTicketResponseDTO, SaveCistDTO cistDTO,
			AgentLevelDataDTO agentLevelData, String module, Boolean isAutoApproved) {

		if (Boolean.TRUE.equals(isAutoApproved)) {
			createTicketResponseDTO.setIsAutoApproved(true);
			cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setL2Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setTicketStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));

		} else {
			createTicketResponseDTO.setIsAutoApproved(false);
			cistDTO.setL1Status(ApplicationConstants.PENDING_STATUS);
			cistDTO.setL2Status(ApplicationConstants.PENDING_STATUS);
			if (BORequestType.RE_KYC.name().equalsIgnoreCase(cistDTO.getTicketCategory())) {
				log.info("making ticket l1 auto approved for re kyc");
				cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
				agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
				agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
				agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
				agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			}
		}

	}

	public void updateTicketAsPerAgent(CreateTicketResponseDTO createTicketResponseDTO, AgentDetail agentDetail,
			SaveCistDTO cistDTO, AgentLevelDataDTO agentLevelData, String module) {
		ValidatorUtility.isNotNull(agentDetail, ResponseCodeConstant.INVALID_AGENT_ID);

		AgentAccessRights agentAccessRights = agentAccessRightsRepository
				.findByUserIdAndModuleIgnoreCase(agentDetail.getAgentDetailId().toString(), module);
		ValidatorUtility.isNotNull(agentAccessRights, ResponseCodeConstant.INVALID_AGENT_ACCESS_RIGHTS);
		log.info("agentAccessRights found for agentId: {}", agentDetail);

		if (ApplicationConstants.NO_MC.equalsIgnoreCase(agentAccessRights.getMakerChecker())) {
			createTicketResponseDTO.setIsAutoApproved(true);
			cistDTO.setRequesterUserType(BOUserType.CHECKER.name());
			cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setL2Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setTicketStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1AgentId(agentDetail.getAgentDetailId().toString());
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));

			agentLevelData.setL2AgentId(agentDetail.getAgentDetailId().toString());
			agentLevelData.setL2AgentName(agentDetail.getAgentName());
			agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));

		} else {
			createTicketResponseDTO.setIsAutoApproved(false);
			cistDTO.setRequesterUserType(BOUserType.MAKER.name());
			cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setL2Status(ApplicationConstants.PENDING_STATUS);
			agentLevelData.setL1AgentId(agentDetail.getAgentDetailId().toString());
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		}
	}
}
