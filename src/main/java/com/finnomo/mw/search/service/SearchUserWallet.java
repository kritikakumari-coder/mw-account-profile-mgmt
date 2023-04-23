/**
 * 
 */
package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerWalletRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sandeep4.chauhan
 *
 */
@Service
@Slf4j
public class SearchUserWallet implements SearchUserService{

	@Autowired
	private CustomerWalletRepository customerWalletRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		// provide your own implementation
		
	}

	@Override
	public Object search(HttpServletRequest request, CustomerProfile profile) {

		Object response = customerWalletRepository.findByCustomerId(profile.getCustomerId());
		
		log.info("Customer wallet found result for customerId : {} is {}", profile.getCustomerId(), response);
		return response;
	}

}
