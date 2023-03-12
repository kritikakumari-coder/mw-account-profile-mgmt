package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.SubKyc;
import com.finnomo.mw.repo.SubKycRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserSubKyc implements SearchUserService {

	@Autowired
	private SubKycRepository subKycRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		List<SubKyc> subKycs = subKycRepository.findAllByCustomerIdAndIsActive(profile.getCustomerId(), Boolean.TRUE);
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		organizationSearchMasterDataObject.setOrgSubKYCList(subKycs);
		log.info("subKyc setted for customerId: ", profile.getCustomerId());
	}

}
