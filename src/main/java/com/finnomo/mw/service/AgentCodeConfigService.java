package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UploadAgentCodeDto;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;

public interface AgentCodeConfigService {

	ResponseDTO getAgentCodeConfig(HttpServletRequest request, Pageable pageable, AgentType agentType);

	ResponseDTO updateAgentCodeConfig(HttpServletRequest request, AgentCodeConfigDto agentCodeConfigDto);

	ResponseDTO saveAgentCodeConfig(HttpServletRequest request, AgentCodeConfigDto agentCodeConfigDto);

	ResponseDTO getAgentCodeConfigDetails(HttpServletRequest request);

	ResponseDTO searchAgentCodeConfig(HttpServletRequest request, AgentType agentType, String searchText,
			Pageable pageable);

	ResponseDTO deleteAgentCodeConfig(HttpServletRequest request, Long agentId);

	String getSampleData(HttpServletRequest request, AgentType agentType);

	ResponseDTO saveAgentCodeConfigsViaFile(HttpServletRequest request, AgentType agentType,
			UploadAgentCodeDto uploadAgentCodeDto);

}
