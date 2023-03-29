package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class OrgUpdateServiceImpl implements OrgUpdateService {

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Autowired
	private BORequestServiceFactory boRequestServiceFactory;

	@Autowired
	private AgentTypeFactory agentTypeFactory;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO orgUpdate(HttpServletRequest request, AgentActionDto agentActionDto) {
		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel))
			agentActionDto.setCustomerId(Utility.getCustomerId(request));

		BORequest boRequest = boRequestServiceFactory.getInstance(agentActionDto.getRequestType());
		agentActionDto = boRequest.buildRequest(agentActionDto);

		boRequest.validateBoRequest(request, agentActionDto);

		Long agentId = Utility.getAgentId(request);
		agentActionDto.setAgentId(agentId);

		if (isSelfAgent(agentId, channel, agentActionDto.getCustomerId())) {
//			direct perfom action
			return boRequest.performAction(request, agentActionDto);
		} else {
//			ticket flow
			if (agentId == null) {
				log.info("agentId is null");
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}
			AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
			if (agentDetail == null) {
				log.info("Invalid agent Details id: {}", agentId);
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}
			agentActionDto.setAgentDetail(agentDetail);

			AgentType agentType = agentTypeFactory.getInstance(agentDetail.getAgentLevel());
			if (agentType == null) {
				log.info("No implementation found for agentLevel: {}", agentDetail.getAgentLevel());
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

//			maker checker flow
			AgentLevelDataDTO agentLevelData = agentType.validateAgentLevelData(agentActionDto);

			TicketDetailsModel ticketDetailsModel = null;
			if (agentActionDto.getTicketId() == null) {
//				TODO: check for any pending ticket for customer and requestType and createTicket
				Long ticketNumber = 1234l;
				agentActionDto.setTicketId(ticketNumber);
				ticketDetailsModel = TicketDetailsModel.builder().ticketNumber(ticketNumber)
						.customerId(agentActionDto.getCustomerId())
						.ticketCategory(agentActionDto.getRequestType().name()).ticketStatus(TicketStatus.PENDING)
						.ticketData(Utility.createTicketData(agentActionDto)).build();
				log.info(ticketDetailsModel.getTicketData());
			} else {
//				TODO: Ticket Service Call
				ticketDetailsModel = TicketDetailsModel.builder().ticketNumber(agentActionDto.getTicketId()).build();
			}

			agentLevelData = agentType.updateAgentLevelData(agentActionDto, agentLevelData);

			return takeAction(request, agentActionDto, boRequest, agentType, agentLevelData, ticketDetailsModel);
		}
	}

	private ResponseDTO takeAction(HttpServletRequest request, AgentActionDto agentActionDto, BORequest boRequest,
			AgentType agentType, AgentLevelDataDTO agentLevelData, TicketDetailsModel ticketDetailsModel) {
		ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.PENDING_CODE,
				agentActionDto.getTicketId());
		if (ticketDetailsModel != null && agentType.isRequestCompleted(agentActionDto)) {
			ticketDetailsModel.setAgentLevelDataId(agentLevelData.getAgentLevelId());
			if (ApprovalStatus.SUCCESS.equals(agentActionDto.getApproveStatus())) {
				ticketDetailsModel.setTicketStatus(TicketStatus.APPROVED);
				responseDTO = boRequest.performAction(request, agentActionDto);
			} else {
				ticketDetailsModel.setTicketStatus(TicketStatus.CLOSED);
				responseDTO = responseDTOBuilder.build(ResponseCodeConstant.REJECTION_CODE);
			}
		}

//			TODO: Save TicketDetailsModel
		return responseDTO;
	}

	private boolean isSelfAgent(Long agentId, Channel channel, Long customerId) {
		if (Channel.APP.equals(channel))
			return true;
		List<AgentDetail> agentDetails = agentDetailRepository.findAllByCustomerId(customerId);
		return agentDetails.stream().anyMatch(x -> x.getAgentDetailId().equals(agentId));
	}

}
