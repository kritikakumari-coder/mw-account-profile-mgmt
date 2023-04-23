package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.AgentCreateUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;

public interface AgentUpdateService {

	ResponseDTO updateAgent(HttpServletRequest request, AgentCreateUpdateDTO agentUpdateDto);

}
