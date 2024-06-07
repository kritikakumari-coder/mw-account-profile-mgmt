package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserAgentDetails implements SearchUserService {

	@Autowired
	private AgentDetailRepository agentDetailRepository;
	

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("finding agents for customerId: {}", profile.getCustomerId());
		AgentDetail agentDetail = null;
		OrganizationDetails org = organizationDetailsRepository.findByOrgId(profile.getCustomerId());
		if (org != null && StringUtils.isNotBlank(org.getAgentMobileNumber())) {
			
			agentDetail = agentDetailRepository.findFirstByCustomerIdAndMobile(profile.getCustomerId(),
					org.getAgentMobileNumber());

		}
		if (agentDetail == null) {
			agentDetail = agentDetailRepository
					.findFirstByOrganizationIdAndAgentRoleLike(String.valueOf(profile.getCustomerId()), "admin");

		}

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		organizationSearchMasterDataObject.setAgentDetail(agentDetail);

		log.info("admin agent added for customerId: {}", profile.getCustomerId());
	}

}
