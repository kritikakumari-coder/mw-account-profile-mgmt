package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.OrgBank.OrganisationSubAccountType;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author sagar.kalra
 */

@Service
public class OrganisationBankRepository {

	@Autowired
	private WebClientUtility webClient;

	public static final String ORGANISATION_CODE = "organisationCode";
	public static final String IS_ACTIVE = "isActive";
	public static final String ORGANISATION_SUB_ACCOUNT_TYPE = "organisationSubAccountType";

	public OrganisationBeneficiaryBank findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(
			Long customerId, boolean value, OrganisationSubAccountType organisationSubAccountType) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANISATION_CODE, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, value, SearchOperation.EQUAL),
				new SearchCriteria(ORGANISATION_SUB_ACCOUNT_TYPE, organisationSubAccountType, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANISATION_BANK, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, OrganisationBeneficiaryBank.class);
	}

}
