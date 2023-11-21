package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrgWpsDetails;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchWpsDetails implements SearchUserService {
	
	@Autowired
	OrganizationDetailsRepository organizationDetailsRepository;
	
	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		// TODO Auto-generated method stub
		OrgWpsDetails wpsDetails = OrgWpsDetails.builder().build();
		log.info("fetching WPS Details");
		// MM-8702 fixed
		wpsDetails.setVirtualIban(profile.getVirtualIban());
		wpsDetails.setVirtualActNumber(profile.getVirtualActNumber());
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		OrganizationDetails organisationDetails = organizationDetailsRepository.findByOrgId(profile.getCustomerId());
		if (organisationDetails != null) {
			wpsDetails.setWpsStatus(organisationDetails.getWpsStatus());
			if (organisationDetails.getWpsStatus() != null)
				wpsDetails.setResponseDescription(organisationDetails.getWpsStatus().getValue());

		}
		organizationSearchMasterDataObject.setWpsDetails(wpsDetails);

	}

}
