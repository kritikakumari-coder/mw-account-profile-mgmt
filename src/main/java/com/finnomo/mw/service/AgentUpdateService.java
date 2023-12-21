package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.AgentUpdateReqDTO;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdateAssignedTicketList;

public interface AgentUpdateService {

	ResponseDTO updateAgent(HttpServletRequest request, AgentUpdateReqDTO agentUpdateDto);

	ResponseDTO deleteAgent(HttpServletRequest request, DeleteBOAgentDTO agentUpdateDto);

	ResponseDTO updateTicketAndDeleteAgent(HttpServletRequest request, UpdateAssignedTicketList agentUpdateDto);

}
