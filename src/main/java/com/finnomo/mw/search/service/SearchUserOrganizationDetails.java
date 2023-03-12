package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrganizationDetails implements SearchUserService {

	@Autowired
	private OrganizationDetailsRepository organisationDetailsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		OrganizationDetails organisationDetails = organisationDetailsRepository.findByOrgId(profile.getCustomerId());
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		organizationSearchMasterDataObject.setOrganisationDetails(organisationDetails);
		log.info("Org Details setted for customerId: ", profile.getCustomerId());
	}

}
