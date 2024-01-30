package com.finnomo.mw.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.UserBasedLocationUpdateService;

@Component
public class LocationUpdateFactory {
	
	
	@Autowired
	private TerminalLocationUpdate terminalUpdate;
	
	@Autowired
	private AgentLocationUpdate agentUpdate;
	
	public UserBasedLocationUpdateService getInstance(UserType userType) {
		switch (userType) {
			case TERMINAL:
				return terminalUpdate;
			case AGENT:
				return agentUpdate;
			default:
				return null;	
		}
	}

}
