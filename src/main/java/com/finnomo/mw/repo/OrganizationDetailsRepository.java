package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class OrganizationDetailsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String ORG_ID = "orgId";

	public OrganizationDetails findByOrgId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ORG_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANIZATION_DETAILS,
				criterias, null);

		return webClient.getFirstInstance(responseDto, OrganizationDetails.class);

	}

	public OrganizationDetails save(OrganizationDetails organizationDetails) {
		return webClient.saveCore(CoreAPIConstants.ORGANIZATION_DETAILS, organizationDetails,
				OrganizationDetails.class);
	}

}
