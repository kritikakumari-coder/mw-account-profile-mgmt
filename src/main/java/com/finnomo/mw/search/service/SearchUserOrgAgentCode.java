package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentCodeConfigRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrgAgentCode implements SearchUserService {

	@Autowired
	private AgentCodeConfigRepository agentCodeConfigRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		if (StringUtils.isBlank(profile.getAgentCode())) {
			log.info("agentCode is blank for customerId: {}", profile.getCustomerId());
			return;
		}

		log.info("searching agent_code details for agentCode: {}", profile.getAgentCode());
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		AgentCodeConfig agentCodeDetails = agentCodeConfigRepository
				.findFirstByAgentCodeIgnoreCaseAndAgentType(profile.getAgentCode(), AgentType.MERCHANT);

		organizationSearchMasterDataObject.setAgentCodeDetails(agentCodeDetails);
		log.info("agentCode Details added for customerId: {}, agentCode: {}", profile.getCustomerId(),
				profile.getAgentCode());
	}

}
