package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AddressRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserAddress implements SearchUserService {

	@Autowired
	private AddressRepository addressRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		List<Address> addresses = addressRepository.findAllByCustomerId(profile.getCustomerId());
		masterData.setCustomerAddresses(addresses);
		log.info("address setted for customerId: ", profile.getCustomerId());
	}

}
