package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentDetailRepository {

	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	public AgentDetail findByCustomerIdAndUserType(Long customerId, UserType userType) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(false, "userType", userType, SearchOperation.MATCH));

//		ResponseDTO responseDto = coreApiProxy.getAgentDetailssByCriteria(criterias);
//
//		return CoreAPIProxy.getDataFromCoreResponse(responseDto, AgentDetail.class);
		return null;
	}

	public AgentDetail findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long customerId, String mobile, Long custId,
			String email) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(false, "mobile", mobile, SearchOperation.MATCH),
				new SearchCriteria(true, "customerId", custId, SearchOperation.EQUAL),
				new SearchCriteria(false, "email", email, SearchOperation.MATCH));

//		ResponseDTO responseDto = webClient.getAgentDetailssByCriteria(criterias);
//
//		return CoreAPIProxy.getDataFromCoreResponse(responseDto, AgentDetail.class);
		return null;

	}
	
	public AgentDetail findByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH), criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);

	}

	public ResponseDTO updateAgentProfile(String agentCode, Map<String, Object> updateParamMap) {
		if (updateParamMap.isEmpty()) {
			log.info("No Profile Update");
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.AGENT_DETAIL.concat(ApplicationConstants.Delimiters.FORWARD_SLASH).concat(agentCode), updateParamMap);
	}

}
