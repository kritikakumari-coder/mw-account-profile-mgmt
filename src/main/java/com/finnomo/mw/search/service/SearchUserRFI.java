package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserRFI implements SearchUserService {

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
				.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(profile.getCustomerId(), true);

		masterData.setRfiFields(rfiFields);
		log.info("RFI setted for customerId: ", profile.getCustomerId());
	}

}
