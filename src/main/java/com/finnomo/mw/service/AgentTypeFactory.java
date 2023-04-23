package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.model.AgentDetail.AgentLevel;

/**
 * @author sagar.kalra
 */

@Service
public class AgentTypeFactory {

	@Autowired
	private MakerAgent makerAgent;

	@Autowired
	private CheckerAgent checkerAgent;

	public AgentType getInstance(AgentLevel agentLevel) {
		AgentType agentType = null;
		switch (agentLevel) {
		case L1:
			agentType = makerAgent;
			break;
		case L2:
			agentType = checkerAgent;
			break;
		default:
			break;
		}
		return agentType;
	}

}
