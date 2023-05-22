package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.repo.OrganisationBankRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrgBank implements SearchUserService {

	@Autowired
	private OrganisationBankRepository organizationBankRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("searching org Banks for customerId: {}", profile.getCustomerId());
		List<OrganisationBeneficiaryBank> organizationBankDetails = organizationBankRepository
				.findAllByOrganisationCodeAndIsActive(profile.getCustomerId(), true);

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		organizationSearchMasterDataObject.setOrgBankDetails(organizationBankDetails);
		log.info("org Banks added for customerId: {}", profile.getCustomerId());
	}

}
