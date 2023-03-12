package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.OrgBank;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class OrgBankRepository {

	@Autowired
	private WebClientUtility webClient;

	public List<OrgBank> findAllByOrganisationCodeAndIsActive(Long organisationCode, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria("organisationCode", organisationCode, SearchOperation.EQUAL),
				new SearchCriteria(false, "isActive", isActive, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORG_BANK, criterias, null);

		return webClient.getInstances(responseDto, OrgBank.class);

	}

}
