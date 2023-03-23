/**
 * 
 */
package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ListAgentDTO;
import com.finnomo.mw.dto.OrganizationDetailsDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */

@Component
public class ListAgentRepository {

	@Autowired
	private WebClientUtility webClient;

	public ResponseDTO getAgentsPageListByOrganization(ListAgentDTO listAgentDTO, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(true, ApplicationConstants.ORGANIZATION_ID, listAgentDTO.getOrgCode(),
						SearchOperation.EQUAL)
//				,new SearchCriteria(true, ApplicationConstants.MOBILE, listAgentDTO.getMobile(), SearchOperation.EQUAL),
//				new SearchCriteria(true, ApplicationConstants.EMAIL, listAgentDTO.getEmailId(),
//						SearchOperation.EQUAL_IGNORE_CASE),
//				new SearchCriteria(true, ApplicationConstants.USER_SUB_TYPE, listAgentDTO.getOrgType(),
//						SearchOperation.EQUAL_IGNORE_CASE)
				);

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO getAgentsFromStartAndEndDate(ListAgentDTO listAgentDTO, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.START_DATE, listAgentDTO.getStartDate(),
						SearchOperation.GREATER_THAN_EQUAL),
				new SearchCriteria(ApplicationConstants.START_DATE, listAgentDTO.getStartDate(),
						SearchOperation.LESS_THAN_EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias,
				Utility.getPageableParams(pageable));
	}

	public ResponseDTO getAgentsList(Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList();
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias,
				Utility.getPageableParams(pageable));

	}

	public OrganizationDetailsDto getOrganistionDetailsByOrgCode(String orgCode) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.ORGANIZATION_ID, orgCode, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ORGANIZATION_DETAILS,
				criterias, null);

		return webClient.getFirstInstance(responseDto, OrganizationDetailsDto.class);
	}

	public List<AgentDetail> getAgentsByOrganization(OrganizationDetails organizationDetailsDto) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(true, ApplicationConstants.ORGANIZATION_ID, organizationDetailsDto.getOrgId(),
						SearchOperation.EQUAL)
//				,new SearchCriteria(true, ApplicationConstants.MOBILE, organizationDetailsDto.getAgentMobileNumber(),
//						SearchOperation.EQUAL),
//				new SearchCriteria(true, ApplicationConstants.EMAIL, organizationDetailsDto.getNotificationEmail(),
//						SearchOperation.EQUAL_IGNORE_CASE),
//				new SearchCriteria(true, ApplicationConstants.USER_SUB_TYPE, organizationDetailsDto.getOrgType(),
//						SearchOperation.EQUAL_IGNORE_CASE)
				);
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);
		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> getAgentsList() {
		List<SearchCriteria> criterias = Arrays.asList();
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);
		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> getAgentFromStartAndEndDate(Long startDate, Long endDate) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.START_DATE, startDate, SearchOperation.GREATER_THAN_EQUAL),
				new SearchCriteria(ApplicationConstants.START_DATE, endDate, SearchOperation.LESS_THAN_EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);

		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> getAgentOrgType(String orgType) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.USER_SUB_TYPE, orgType, SearchOperation.EQUAL_IGNORE_CASE));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);
		return webClient.getInstances(responseDto, AgentDetail.class);
	}

}
