package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

/**
 * 
 * @author biswa.sahoo
 *
 */
@Component
public class AgentRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String ORGANIZATION_ID = "organizationId";
	private static final String ID = "id";
	private static final String SIGNATORY_USER_TYPE = "userType";

	public List<Agent> findAllByOrganisationIdAndSignatoryUserType(String organisationId,
			SignatoryUserType signatoryUserType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_ID, organisationId, SearchOperation.EQUAL),
				new SearchCriteria(SIGNATORY_USER_TYPE, signatoryUserType, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT, criterias, null);

		return webClient.getInstances(responseDto, Agent.class);
	}

	public Agent findFirstByOrganisationIdAndSignatoryUserType(String organisationId,
			SignatoryUserType signatoryUserType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_ID, organisationId, SearchOperation.EQUAL),
				new SearchCriteria(SIGNATORY_USER_TYPE, signatoryUserType, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT, criterias, null);

		return webClient.getFirstInstance(responseDto, Agent.class);
	}
	public List<Agent> findAllByOrganisationId(Long organisationId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_ID, organisationId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT, criterias, null);

		return webClient.getInstances(responseDto, Agent.class);
	}
	public Agent findById(Long id) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ID, id, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT, criterias, null);

		return webClient.getFirstInstance(responseDto, Agent.class);
	}

}
