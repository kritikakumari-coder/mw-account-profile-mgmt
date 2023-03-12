package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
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
		masterData.setCustomerKyc(customerKyc);
		log.info("Kyc setted for customerId: ", profile.getCustomerId());
	}

}
