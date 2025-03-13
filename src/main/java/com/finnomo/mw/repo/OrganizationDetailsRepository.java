package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OrganizationDetailsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String ORG_ID = "orgId";
	private static final String NOTIFICATION_EMAIL = "notificationEmail";
	public static final String CR_NO="crNo";
	public static final String CR_EXPIRY="crExpiry";
	public static final String AGENT_MOBILE_NUMBER = "agentMobileNumber";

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

	public OrganizationDetails update(OrganizationDetails organizationDetails, Map<String, Object> orgDetailsUpdates) {
		if (orgDetailsUpdates == null || orgDetailsUpdates.isEmpty()) {
			log.info("No orgDetails Updates");
			return organizationDetails;
		}
		return webClient.updateCore(CoreAPIConstants.ORGANIZATION_DETAILS + organizationDetails.getId(),
				orgDetailsUpdates, OrganizationDetails.class);
	}

	public OrganizationDetails findByEmailId(String emailId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(NOTIFICATION_EMAIL, emailId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANIZATION_DETAILS,
				criterias, null);

		return webClient.getFirstInstance(responseDto, OrganizationDetails.class);
	}
	
	public List<OrganizationDetails> findAllByCrNo(String crNo) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(CR_NO, crNo, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANIZATION_DETAILS,
				criterias, null);

		return webClient.getInstances(responseDto, OrganizationDetails.class);

	}
	
	public OrganizationDetails findByOrgIdAndAgentMobile(Long customerId, String agentMobile) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ORG_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(AGENT_MOBILE_NUMBER, agentMobile, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANIZATION_DETAILS,
				criterias, null);

		return webClient.getFirstInstance(responseDto, OrganizationDetails.class);

	}

	public List<OrgCC> findOrgCCsByOrgId(OrgCC orgCCRequest) {
		return webClient.getActiveCCDetails(orgCCRequest);
	}

}
