package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class CustomerRFIFieldsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String IS_ACTIVE = "isActive";

	public List<CustomerRFIFields> findAllByCustomerIdAndIsActive(Long customerId, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_RFI_FIELD, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerRFIFields.class);
	}

	public List<CustomerRFIFields> findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(Long customerId,
			boolean isActive) {
		List<CustomerRFIFields> customerRFIFields = findAllByCustomerIdAndIsActive(customerId, isActive);
		return customerRFIFields.stream().filter(f -> f.getRfiFieldValue() == null).collect(Collectors.toList());
	}
}
