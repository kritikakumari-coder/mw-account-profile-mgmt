/**
 * 
 */
package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.repo.CustomerWalletRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sandeep4.chauhan
 *
 */
@Service
@Slf4j
public class SearchUserWallet implements SearchUserService {

	@Autowired
	private CustomerWalletRepository customerWalletRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		// provide your own implementation

	}

	public CustomerWallet search(CustomerProfile profile) {

		log.info("finding wallet for customerId: {}", profile.getCustomerId());
		CustomerWallet wallet = customerWalletRepository.findByCustomerId(profile.getCustomerId());

		log.info("wallet found result for customerId : {}", profile.getCustomerId());
		return wallet;
	}

}
