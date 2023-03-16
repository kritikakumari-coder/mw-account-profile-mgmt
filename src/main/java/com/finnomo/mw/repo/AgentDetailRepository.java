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
	private static final String MOBILE = "mobile";
	private static final String EMAIL = "email";
	private static final String CUSTOMER_ID = "customerId";

	public AgentDetail findFirstByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
	}
	
	public AgentDetail findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long customerId1,String mobile,Long customerId2,String email) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId1, SearchOperation.EQUAL),
				new SearchCriteria(false,MOBILE, mobile, SearchOperation.MATCH),
				new SearchCriteria(true,CUSTOMER_ID, customerId2, SearchOperation.EQUAL),
				new SearchCriteria(false,EMAIL, email, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentDetail.class);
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
