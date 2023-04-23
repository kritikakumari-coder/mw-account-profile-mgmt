package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserSignatory implements SearchUserService {

	@Autowired
	private AgentRepository agentRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		List<Agent> signatories = agentRepository.findAllByOrganisationIdAndSignatoryUserType(String.valueOf(profile.getCustomerId()),
				SignatoryUserType.SIGNATORY);
		organizationSearchMasterDataObject.setSignatories(signatories);

		Agent powerOfAttorney = agentRepository.findFirstByOrganisationIdAndSignatoryUserType(String.valueOf(profile.getCustomerId()),
				SignatoryUserType.POWER_OF_ATTORNEY);
		organizationSearchMasterDataObject.setPowerOfAttorney(powerOfAttorney);

		log.info("signatories setted for customerId: ", profile.getCustomerId());
	}

}
