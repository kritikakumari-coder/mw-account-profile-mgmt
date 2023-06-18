/**
 * 
 */
package com.finnomo.mw.repo;

import static com.finnomo.mw.util.SearchCriteria.SearchOperation.EQUAL;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */

@Component
public class RolesAccessMappingRepository {

	@Autowired
	private WebClientUtility webClient;
	private static final String URL = CoreAPIConstants.ROLE_ACCESS_MAPPING;
	private static final Class<RolesAccessMapping> CLASS = RolesAccessMapping.class;

	public static final String ORGANIZATION_CODE = "organizationCode";
	public static final String TICKET_STATUS = "ticketStatus";
	public static final String TICKET_ID = "ticketId";

	public List<RolesAccessMapping> findAllByMerchantSubTypeAndOrgSubType(String agentType, String userSubType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.MERCHANT_SUB_TYPE, agentType, EQUAL),
				new SearchCriteria(ApplicationConstants.ORG_SUB_TYPE, userSubType, EQUAL),
				new SearchCriteria(ApplicationConstants.IS_ACTIVE, true, EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias, null);

		return webClient.getInstances(responseDto, RolesAccessMapping.class);
	}

	public RolesAccessMapping findByOrganizationCodeAndTicketStatus(Long organizationCode, TicketStatus ticketStatus) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ORGANIZATION_CODE, organizationCode, EQUAL),
				new SearchCriteria(TICKET_STATUS, ticketStatus, EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(URL, criterias, null);
		return webClient.getFirstInstance(responseDTO, CLASS);
	}

	public RolesAccessMapping findByOrganizationCodeAndTicketId(Long organizationCode, Long ticketId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ORGANIZATION_CODE, organizationCode, EQUAL),
				new SearchCriteria(TICKET_ID, ticketId, EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(URL, criterias, null);
		return webClient.getFirstInstance(responseDTO, CLASS);
	}

	public RolesAccessMapping findByOrganizationCodeAndIsActive(Long organizationCode, Boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ORGANIZATION_CODE, organizationCode, EQUAL),
				new SearchCriteria(ApplicationConstants.IS_ACTIVE, isActive, EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(URL, criterias, null);
		return webClient.getFirstInstance(responseDTO, CLASS);
	}

	public RolesAccessMapping save(RolesAccessMapping rolesAccessMapping) {
		return webClient.saveCore(URL, rolesAccessMapping, CLASS);
	}

}
