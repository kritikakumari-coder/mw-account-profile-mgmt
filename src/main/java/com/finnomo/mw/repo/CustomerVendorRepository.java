package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerVendorProfile;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;


@Component
public class CustomerVendorRepository {

	@Autowired
	private WebClientUtility webClient;
	
	public CustomerVendorProfile findByCustomerId(Long customerId) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_VENDOR, criterias, null);

		return webClient.getFirstInstance(responseDTO, CustomerVendorProfile.class);
	}

}
