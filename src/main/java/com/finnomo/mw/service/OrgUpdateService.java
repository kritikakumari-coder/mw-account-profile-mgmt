package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.ResponseDTO;

/**
 * @author sagar.kalra
 */

public interface OrgUpdateService {

	ResponseDTO orgUpdate(HttpServletRequest request, AgentActionDto agentActionDto);

}
