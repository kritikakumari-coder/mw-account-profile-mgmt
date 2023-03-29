package com.finnomo.mw.service;

import java.sql.Timestamp;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.enums.ApprovalStatus;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class MakerAgent extends AgentType {

	@Override
	public AgentLevelDataDTO validateAgentLevelData(AgentActionDto agentActionDto) {
		validateAgentAction(agentActionDto);
		AgentLevelDataDTO agentLevelData = getAgentLevelData(agentActionDto);
		if (agentLevelData == null) {
			log.info("A new request for ticket: {}", agentActionDto.getTicketId());
			agentLevelData = AgentLevelDataDTO.builder().customerId(agentActionDto.getCustomerId()).build();
		}
		return agentLevelData;
	}

	@Override
	public AgentLevelDataDTO updateAgentLevelData(AgentActionDto agentActionDto, AgentLevelDataDTO agentLevelData) {
		agentLevelData.setCreationDateTime(new Timestamp(System.currentTimeMillis()));

		agentLevelData.setModule(agentActionDto.getRequestType());
		agentLevelData.setL1AgentId(agentActionDto.getAgentId().toString());
		agentLevelData.setL1AgentName(agentActionDto.getAgentDetail().getAgentName());
		agentLevelData.setL1ApproveComment(agentActionDto.getApproveComment());
		agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		agentLevelData.setL1ApproveReason(agentActionDto.getApproveReason());
		agentLevelData.setL1ApproveStatus(agentActionDto.getApproveStatus().toString());

		agentLevelData.setRecordId(
				agentActionDto.getTicketId() == null ? null : String.valueOf(agentActionDto.getTicketId()));

		if (isRequestCompleted(agentActionDto)) {
//			auto approved or auto rejected
			if (ApprovalStatus.FAILURE.equals(agentActionDto.getApproveStatus())) {
				agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_REJECTED);
				agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_REJECTED);
			} else {
				agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
				agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
			}

			agentLevelData.setL2ApproveStatus(agentActionDto.getApproveStatus().toString());
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));

		}

		return agentLevelDataRepository.save(agentLevelData);
	}

	@Override
	public boolean isRequestCompleted(AgentActionDto agentActionDto) {
		return Boolean.FALSE.equals(agentActionDto.getIsCheckerReqd());
	}

}
