package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerVendorProfile;
import com.finnomo.mw.repo.CustomerVendorRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchUserVendorProfile implements SearchUserService {

	@Autowired
	private CustomerVendorRepository customerVendorRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		CustomerVendorProfile customerVendorProfile = customerVendorRepository
				.findByCustomerId(profile.getCustomerId());

		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			organizationSearchMasterDataObject.setOrgVendorProfile(customerVendorProfile);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			customerSearchMasterDataObject.setCustomerVendorProfile(customerVendorProfile);
		}

		log.info("customerVendorProfile setted for customerId: ", profile.getCustomerId());
	}

}
