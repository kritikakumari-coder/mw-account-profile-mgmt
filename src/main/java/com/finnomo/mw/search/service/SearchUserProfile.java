package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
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
		CustomerSearchMasterDataObject customerMasterDataObject = SearchMasterDataObject
				.getCustomerMasterDataObject(masterData);
		customerMasterDataObject.setCustomerProfile(profile);
		log.info("profile setted for customerId: ", profile.getCustomerId());
	}

}
