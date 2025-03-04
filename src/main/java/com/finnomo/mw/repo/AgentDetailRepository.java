package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.AgentDetail.AgentLevel;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentDetailRepository {

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	private static final String MOBILE = "mobile";
	private static final String EMAIL = "email";
	private static final String ORGANIZATION_ID = "organizationId";
	private static final String CUSTOMER_ID = "customerId";
	private static final String AGENT_DETAIL_ID = "agentDetailId";
	private static final String AGENT_NAME = "agentName";
	private static final String IS_DELETED = "isDeleted";
	private static final String AGENT_LEVEL = "agentLevel";
	private static final String USER_SUBTYPE = "userSubType";
	private static final String IS_ADMIN = "isAdmin";



	public AgentDetail findByAgentId(Long agentDetailId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(AGENT_DETAIL_ID, agentDetailId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> findAllByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public AgentDetail findFirstByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public AgentDetail findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long customerId1, String mobile, String email) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(true, MOBILE, mobile, SearchOperation.MATCH),
				new SearchCriteria(true, EMAIL, email, SearchOperation.MATCH),
				new SearchCriteria(CUSTOMER_ID, customerId1, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public AgentDetail findByCustomerId(Long agentId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.AGENT_CODE, agentId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(
				CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);

	}

	public ResponseDTO updateAgentProfile(String agentCode, Map<String, Object> updateParamMap) {
		if (updateParamMap.isEmpty()) {
			log.info("No Profile Update");
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.AGENT_DETAIL.concat(agentCode), updateParamMap);
	}

	public AgentDetail findFirstByOrganisationIdAndEmailId(Long organizationId, String email) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_ID, organizationId, SearchOperation.EQUAL),
				new SearchCriteria(EMAIL, email, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> findAllByOrganizationId(String orgId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ORGANIZATION_ID, orgId, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public AgentDetail findByOrganizationIdAndAgentRoleLike(String orgId, String agentRole) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ORGANIZATION_ID, orgId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ADMIN, Boolean.TRUE, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public AgentDetail findFirstByOrganizationIdAndAgentRoleLike(String orgId, String agentRole) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(IS_ADMIN, Boolean.TRUE, SearchOperation.EQUAL),
				new SearchCriteria(ORGANIZATION_ID, orgId, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public ResponseDTO findAllByOrganizationId(String orgId, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ORGANIZATION_ID, orgId, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteriaWebclient(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllBySearchText(String searchText, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, AGENT_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, EMAIL, searchText, SearchOperation.MATCH_IGNORE_CASE));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllBySearchTextAndOrgId(String searchText, String orgId, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(

				new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, AGENT_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, EMAIL, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(ORGANIZATION_ID, orgId, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllByCustomerIdAndAgentLevelIn(Long customerId, List<AgentLevel> agentLevels,
			Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(AGENT_LEVEL, agentLevels, SearchOperation.IN),
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));

	}
	
	public ResponseDTO findAllByCustomerIdAndUserSubTypeAndAgentLevelIn(Long customerId,UserSubType userSubType, List<AgentLevel> agentLevels,
			Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(AGENT_LEVEL, agentLevels, SearchOperation.IN),
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_SUBTYPE, userSubType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));

	}


	public ResponseDTO findAll(Pageable pageable) {
		List<SearchCriteria> criterias = new ArrayList<>();
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL,criterias ,
				Utility.getPageableParams(pageable));

	}

	public AgentDetail findAdminAgent(Long orgId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(IS_ADMIN, Boolean.TRUE, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, orgId, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.IS_DELETED, false, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);
		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public AgentDetail findByMobile(String mobile) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}

	public ResponseDTO findAllActiveAgents(Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));
		
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL,criterias ,
				Utility.getPageableParams(pageable));
	}

	public ResponseDTO findAllByCustomerIdAndSearchTextAndAgentLevelIn(Long customerId, String searchText,
			List<AgentLevel> agentLevels, Pageable pageable) {
	List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, AGENT_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(true, EMAIL, searchText, SearchOperation.MATCH_IGNORE_CASE),	
				new SearchCriteria(AGENT_LEVEL, agentLevels, SearchOperation.IN),
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias,
				Utility.getPageableParams(pageable));	
		}
	public AgentDetail save(AgentDetail agentDetail) {
		return webClient.saveCore(CoreAPIConstants.AGENT_DETAIL, agentDetail, null);
	}

//    public List<AgentDetail> findFirstByMobileOrNameOrEmail(String mobile) {
//        log.info("Fetching agent data from core with username : {}", mobile);
//        List<SearchCriteria> criterias = Arrays.asList(
//                new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL),
//                new SearchCriteria(true, AGENT_NAME, mobile, SearchOperation.EQUAL),
//                new SearchCriteria(true, EMAIL, mobile, SearchOperation.EQUAL_IGNORE_CASE),
//                new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
//
//        ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);
//
//        return webClient.getInstances(responseDto, AgentDetail.class);
//    }

    public AgentDetail findByEmail(String email) {
        log.info("Fetching agent data from core with email : {}", email);
        List<SearchCriteria> criterias = Arrays.asList(
                new SearchCriteria(EMAIL, email, SearchOperation.EQUAL_IGNORE_CASE),
                new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

        ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);
        return webClient.getFirstInstance(responseDto, AgentDetail.class);
    }

	public List<AgentDetail> findAgentReportList(HttpServletRequest request, FetchDto fetchDto) {
		ResponseDTO responseDto = webClient.getAgentReportData(CoreAPIConstants.AGENT_REPORT_LIST, fetchDto);
		return webClient.getInstances(responseDto, AgentDetail.class);
	}

	public List<AgentDetail> getAgentDetails(Long agentDetailId, String requiredRights) {
		String url = CoreAPIConstants.AGENT_DETAIL_WITH_ACCESS;
		ResponseDTO responseDTO = webClient.getAgentDetails(url, String.valueOf(agentDetailId), requiredRights);
		return responseDTO == null ? new ArrayList<>() : webClient.getInstances(responseDTO, AgentDetail.class);
	}

}
