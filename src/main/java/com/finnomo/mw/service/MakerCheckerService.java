package com.finnomo.mw.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.AgentDetail.AgentLevel;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentDetailRepository;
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
	@Autowired
	private AgentDetailRepository agentDetailRepository;

	public AgentLevelDataDTO createAgentLevelData(ClaimAccountDTO claimAccountDTO, AgentLevelDataDTO agentLevelData,
			String agentId) {
		AgentDetail agentDetail = agentDetailRepository.findByAgentId(Long.valueOf(agentId));

		agentLevelData.setModule(claimAccountDTO.getRequestType());
		agentLevelData.setModule(BORequestType.CLAIM_ACCOUNT);
		if (agentDetail.getAgentLevel() == AgentLevel.L2) {
			agentLevelData.setL2ApproveComment(claimAccountDTO.getApproveComment());
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			agentLevelData.setL2ApproveReason(claimAccountDTO.getApproveReason());
			agentLevelData.setL2ApproveStatus(claimAccountDTO.getApproveStatus().name());
			agentLevelData.setL2AgentId(agentId);
			agentLevelData.setL2AgentName(agentDetail.getAgentName());
		} else {
			agentLevelData.setL1ApproveComment(claimAccountDTO.getApproveComment());
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			agentLevelData.setL1ApproveReason(claimAccountDTO.getApproveReason());
			agentLevelData.setL1ApproveStatus(claimAccountDTO.getApproveStatus().name());
			agentLevelData.setL1AgentId(agentId);
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
		}

		return updateAgentLevelData(agentLevelData, claimAccountDTO.getMobile());

	}

	private AgentLevelDataDTO updateAgentLevelData(AgentLevelDataDTO agentLevelData, String mobile) {
		log.info(LoggerConstants.ENTRY_INTO + "updateAgentLevelData()");
		UserType userType = getUserType();
		UserSubType userSubType = getUserSubType();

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

	private UserType getUserType() {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		return Utility.getUserType(request);
	}

	private UserSubType getUserSubType() {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getRequest();
		return Utility.getUserSubType(request);
	}

	public AgentLevelDataDTO createAgentLevelData(DelinkRequestDTO delinkRequestDTO, AgentLevelDataDTO agentLevelData,
			String agentId) {
		AgentDetail agentDetail = agentDetailRepository.findByAgentId(Long.valueOf(agentId));

		agentLevelData.setModule(delinkRequestDTO.getRequestType());
		agentLevelData.setModule(BORequestType.QUESTION_ANSWER);
		if (agentDetail.getAgentLevel() == AgentLevel.L2) {
			agentLevelData.setL2ApproveComment(delinkRequestDTO.getApproveComment());
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			agentLevelData.setL2ApproveReason(delinkRequestDTO.getApproveReason());
			agentLevelData.setL2ApproveStatus(delinkRequestDTO.getApproveStatus().name());
			agentLevelData.setL2AgentId(agentId);
			agentLevelData.setL2AgentName(agentDetail.getAgentName());
		} else {
			agentLevelData.setL1ApproveComment(delinkRequestDTO.getApproveComment());
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
			agentLevelData.setL1ApproveReason(delinkRequestDTO.getApproveReason());
			agentLevelData.setL1ApproveStatus(delinkRequestDTO.getApproveStatus().name());
			agentLevelData.setL1AgentId(agentId);
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
		}

		return updateAgentLevelData(agentLevelData, delinkRequestDTO.getMobile());
	}

}
