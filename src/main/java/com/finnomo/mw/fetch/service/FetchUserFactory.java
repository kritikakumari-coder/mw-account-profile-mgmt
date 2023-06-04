package com.finnomo.mw.fetch.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.service.AgentFetchServiceImpl;
import com.finnomo.mw.service.StoreFetchServiceImpl;
import com.finnomo.mw.service.TerminalFetchServiceImpl;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class FetchUserFactory {
	@Autowired
	private FetchUpdatedOrgDtls fetchUpdatedOrgDtls;
	
	@Autowired
	private FetchUserBalance fetchUserBalance;
	
	@Autowired
	private FetchUserAmlRfi fetchUserAmlRfi;
	
	@Autowired
	private FetchOrgAccessRoles fetchOrgAccessRoles;
	
	@Autowired
	private AgentFetchServiceImpl agentFetchService;
	
	@Autowired
	private FetchOrgAccessFunctionalities fetchOrgAccessFunctionalities;
	
	@Autowired
	private FetchOrgSignatory fetchOrgSignatory;
	
	@Autowired
	private FetchAgentAccessRights fetchAgentAccessRights;
	
	@Autowired
	private StoreFetchServiceImpl storeFetchService;
	
	@Autowired
	private TerminalFetchServiceImpl terminalFetchService;
	
	public FetchUserService getInstance(SearchUserEnum searchUserEnum) {
		FetchUserService userService = null;
		log.info("getInstance(), searchUserEnum: {}", searchUserEnum);
		switch (searchUserEnum) {
		case UPDATED_ORG_DTLS:
			userService = fetchUpdatedOrgDtls;
			break;
		case BALANCE:
		case WALLET:
			userService = fetchUserBalance;
			break;
		case AML_RFI:
			userService = fetchUserAmlRfi;
			break;
		case ACCESS_ROLES:
			userService = fetchOrgAccessRoles;
			break;
		case ORG_ACCESS_FUNC:
			userService = fetchOrgAccessFunctionalities;
			break;
		case ORG_AGENT:
			userService = agentFetchService;
			break;
		case SIGNATORY:
			userService = fetchOrgSignatory;
			break;
		case ORG_STORE:
			userService = storeFetchService;
			break;
		case AGENT_ACCESS_RIGHTS:
			userService = fetchAgentAccessRights;
			break;
		case TERMINAL:
			userService = terminalFetchService;
			break;
		default:
			break;
		}
		return userService;
	}
	
}
