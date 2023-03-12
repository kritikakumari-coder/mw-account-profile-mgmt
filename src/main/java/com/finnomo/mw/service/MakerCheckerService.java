package com.finnomo.mw.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.AgentInfoDTO;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MakerCheckerService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private AgentLevelDataRepository agentLevelDataRepository;

	public AgentLevelDataDTO createMakerAgent(AgentInfoDTO agentInfoDTO, AgentLevelDataDTO agentLevelData) {

		agentLevelData.setCreationDateTime(new Timestamp(System.currentTimeMillis()));

		agentLevelData.setModule(agentInfoDTO.getRequestType());
		agentLevelData.setL1AgentId(agentInfoDTO.getAgentId());
		agentLevelData.setL1AgentName(agentInfoDTO.getAgentName());
		agentLevelData.setL1ApproveComment(agentInfoDTO.getAprroveComment());
		agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		agentLevelData.setL1ApproveReason(agentInfoDTO.getApproveReason());
		agentLevelData.setL1ApproveStatus(agentInfoDTO.getApproveStatus().toString());
		return updateAgentLevelData(agentLevelData, agentInfoDTO.getMobile(), agentInfoDTO);

	}

	private AgentLevelDataDTO updateAgentLevelData(AgentLevelDataDTO agentLevelData, String mobile,
			AgentInfoDTO agentInfoDTO) {
		log.info(LoggerConstants.ENTRY_INTO + "updateAgentLevelData()");
		UserType userType = getUserType(agentInfoDTO);
		UserSubType userSubType = getUserSubType(agentInfoDTO);

		CustomerProfile profileInstance = customerProfileRepository.findFirstByMobileAndUserTypeAndUserSubType(mobile,
				userType, userSubType);
		if (profileInstance != null) {
			agentLevelData.setCustomerId(profileInstance.getCustomerId());
			agentLevelData.setRecordId(profileInstance.getCustomerProfileId().toString());
		} else {
			agentLevelData.setCustomerId(0l);
			agentLevelData.setRecordId(ApplicationConstants.Delimiters.SPACE);
		}
		log.info(LoggerConstants.EXIT_FROM + "updateAgentLevelData()");
		return agentLevelDataRepository.save(agentLevelData);

	}

	private UserType getUserType(AgentInfoDTO agentInfoDTO) {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		return agentInfoDTO.getUserTypeCheck() == null ? Utility.getUserType(request) : agentInfoDTO.getUserTypeCheck();
	}

	private UserSubType getUserSubType(AgentInfoDTO agentInfoDTO) {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		return agentInfoDTO.getUserSubType() == null ? Utility.getUserSubType(request) : agentInfoDTO.getUserSubType();
	}
}
