package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrganizationAdditionalFieldsDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrgAdditionalFields implements SearchUserService {

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("searching org additional fields for customerId: {}", profile.getCustomerId());

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(profile.getCustomerId());
		ValidatorUtility.isNotNull(orgDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);
		OrganizationAdditionalFieldsDTO organizationAdditionalFieldsDTO = null;

		organizationAdditionalFieldsDTO = OrganizationAdditionalFieldsDTO.builder().crExpiry(orgDetails.getCrExpiry())
				.build();
		organizationSearchMasterDataObject.setOrgAdditionalFields(organizationAdditionalFieldsDTO);

	}

}
