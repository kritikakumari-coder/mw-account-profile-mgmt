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
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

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

		log.info("customerId for orgUpdate: {}", agentActionDto.getCustomerId());
		BORequest boRequest = boRequestServiceFactory.getInstance(agentActionDto.getRequestType());
		agentActionDto = boRequest.buildRequest(agentActionDto);

		boRequest.validateBoRequest(request, agentActionDto);
		log.info("boRequest validated, requestType: {}", agentActionDto.getRequestType());

		Long agentId = Utility.getAgentId(request);
		agentActionDto.setAgentId(agentId);

		if (!boRequest.isTicketMandatory() && isSelfAgent(agentId, channel, agentActionDto.getCustomerId())) {
//			direct perfom action
			return boRequest.performAction(request, agentActionDto);
		} else if (boRequest.isTicketMandatory() && Channel.APP.equals(channel)) {
			return boRequest.initiateBoRequest(request, agentActionDto);
		} else {
//			ticket flow
			log.info("agentId: {}", agentId);
			ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_REQUEST_CODE);

			AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
			ValidatorUtility.isNotNull(agentDetail, ResponseCodeConstant.INVALID_REQUEST_CODE);

			agentActionDto.setAgentDetail(agentDetail);

			AgentType agentType = agentTypeFactory.getInstance(agentDetail.getAgentLevel());
			ValidatorUtility.isNotNull(agentType, ResponseCodeConstant.INVALID_REQUEST_CODE);

//			maker checker flow
			AgentLevelDataDTO agentLevelData = agentType.validateAgentLevelData(agentActionDto);

			if (agentActionDto.getTicketDetailsModel() == null) {
				ResponseDTO responseDTO = boRequest.initiateBoRequest(request, agentActionDto);
				if (responseDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE)
					return responseDTO;
			}

			agentLevelData = agentType.updateAgentLevelData(agentActionDto, agentLevelData);

			return takeAction(request, agentActionDto, boRequest, agentType, agentLevelData);
		}
	}

	private ResponseDTO takeAction(HttpServletRequest request, AgentActionDto agentActionDto, BORequest boRequest,
			AgentType agentType, AgentLevelDataDTO agentLevelData) {
		ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.PENDING_CODE,
				agentActionDto.getTicketId());
		TicketDetailsModel ticketDetailsModel = agentActionDto.getTicketDetailsModel();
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
