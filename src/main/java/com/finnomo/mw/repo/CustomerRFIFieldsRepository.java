package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class CustomerRFIFieldsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String IS_ACTIVE = "isActive";

	public List<CustomerRFIFields> findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(Long customerId,
			boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_RFI_FIELD, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerRFIFields.class);
	}
}
