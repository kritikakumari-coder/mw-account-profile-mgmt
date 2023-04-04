package com.finnomo.mw.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.repo.AgentLevelDataRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Slf4j
public abstract class AgentType {

	@Autowired
	protected AgentLevelDataRepository agentLevelDataRepository;

	public abstract AgentLevelDataDTO validateAgentLevelData(AgentActionDto agentActionDto);

	public abstract AgentLevelDataDTO updateAgentLevelData(AgentActionDto agentActionDto,
			AgentLevelDataDTO agentLevelData);

	public abstract boolean isRequestCompleted(AgentActionDto agentActionDto);

	protected void validateAgentAction(AgentActionDto agentActionDto) {
		if (StringUtils.isAnyBlank(agentActionDto.getApproveReason(), agentActionDto.getApproveComment())
				|| agentActionDto.getApproveStatus() == null) {
			log.info("agent reason: {} or comment:{} or status: {} is null", agentActionDto.getApproveReason(),
					agentActionDto.getApproveComment(), agentActionDto.getApproveStatus());
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

	protected AgentLevelDataDTO getAgentLevelData(AgentActionDto agentActionDto) {
		if (agentActionDto.getTicketId() == null)
			return null;
		return agentLevelDataRepository.findByTicketId(String.valueOf(agentActionDto.getTicketId()));
	}

}
