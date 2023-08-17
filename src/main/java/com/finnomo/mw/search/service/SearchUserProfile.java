package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserProfile implements SearchUserService {

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			organizationSearchMasterDataObject.setOrgProfile(profile);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			// change userType wrt MM-7075
			if(UserSubType.LEAD.equals(profile.getUserSubType())){
				profile.setUserType(UserType.CUSTOMER_LEAD);
			}
			customerSearchMasterDataObject.setCustomerProfile(profile);
		}
		log.info("profile setted for customerId: {}", profile.getCustomerId());
	}

}
