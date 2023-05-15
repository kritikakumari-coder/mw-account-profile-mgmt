package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerKycRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserKyc implements SearchUserService {

	@Autowired
	private CustomerKycRepository customerKycRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());

		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			organizationSearchMasterDataObject.setOrgKyc(customerKyc);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			customerSearchMasterDataObject.setCustomerKyc(customerKyc);
		}
		log.info("Kyc setted for customerId: {}", profile.getCustomerId());
	}

}
