package com.finnomo.mw.service;

import java.sql.Timestamp;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.exception.ValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class CheckerAgent extends AgentType {

	@Override
	public AgentLevelDataDTO validateAgentLevelData(AgentActionDto agentActionDto) {
		validateAgentAction(agentActionDto);
		AgentLevelDataDTO agentLevelData = getAgentLevelData(agentActionDto);

		if (agentLevelData == null) {
			log.info("for Checker agentLevelData should exist");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		if (StringUtils.isBlank(agentLevelData.getL1ApproveStatus())
				|| !agentLevelData.getL1ApproveStatus().equalsIgnoreCase(ApplicationConstants.SUCCESS)) {
			log.info("Rejected by L1, So L1L2 Mismatch, L1Status: {}", agentLevelData.getL1ApproveStatus());
			throw new ValidationException(ResponseCodeConstant.L1_L2_MISMATCH_CODE);
		}
		return agentLevelData;
	}

	@Override
	public AgentLevelDataDTO updateAgentLevelData(AgentActionDto agentActionDto, AgentLevelDataDTO agentLevelData) {

		agentLevelData.setL2AgentId(agentActionDto.getAgentId().toString());
		agentLevelData.setL2AgentName(agentActionDto.getAgentDetail().getAgentName());
		agentLevelData.setL2ApproveComment(agentActionDto.getApproveComment());
		agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		agentLevelData.setL2ApproveReason(agentActionDto.getApproveReason());
		agentLevelData.setL2ApproveStatus(agentActionDto.getApproveStatus().toString());

		return agentLevelDataRepository.save(agentLevelData);
	}

	@Override
	public boolean isRequestCompleted(AgentActionDto agentActionDto) {
		return true;
	}

}
