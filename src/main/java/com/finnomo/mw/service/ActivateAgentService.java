package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.BulkActivateAgents;
import com.finnomo.mw.dto.ResponseDTO;

public interface ActivateAgentService {

	ResponseDTO bulkActivateAgents(HttpServletRequest request, BulkActivateAgents model);

}
