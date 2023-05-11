package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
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
		masterData.setCustomerVendorProfile(customerVendorProfile);
		log.info("customerVendorProfile setted for customerId: ", profile.getCustomerId());
	}

}
