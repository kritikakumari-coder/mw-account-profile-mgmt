package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganisationBeneficiaryBank.OrganizationSubAccountType;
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

	private static final String URL = CoreAPIConstants.ORGANIZATION_BANK;
	private static final Class<OrganisationBeneficiaryBank> CLASS = OrganisationBeneficiaryBank.class;
	public static final String ORGANIZATION_CODE = "organizationCode";
	public static final String IS_ACTIVE = "isActive";
	public static final String ORGANIZATION_SUB_ACCOUNT_TYPE = "organizationSubAccountType";

	public OrganisationBeneficiaryBank findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(
			Long customerId, boolean value, OrganizationSubAccountType organisationSubAccountType) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_CODE, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, value, SearchOperation.EQUAL),
				new SearchCriteria(ORGANIZATION_SUB_ACCOUNT_TYPE, organisationSubAccountType, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(URL, criterias, null);

		return webClient.getFirstInstance(responseDTO, CLASS);
	}

	public List<OrganisationBeneficiaryBank> findAllByOrganisationCodeAndIsActive(Long customerId, boolean value) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_CODE, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, value, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(URL, criterias, null);

		return webClient.getInstances(responseDTO, CLASS);
	}

	public OrganisationBeneficiaryBank save(OrganisationBeneficiaryBank organisationBeneficiaryBank) {
		return webClient.saveCore(URL, organisationBeneficiaryBank, CLASS);
	}

}
