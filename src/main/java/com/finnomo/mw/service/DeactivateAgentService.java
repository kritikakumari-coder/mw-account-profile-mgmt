package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.BulkActivateAgents;
import com.finnomo.mw.dto.ResponseDTO;

public interface DeactivateAgentService {

	ResponseDTO bulkDeactivateAgents(HttpServletRequest request, BulkActivateAgents model);

}
