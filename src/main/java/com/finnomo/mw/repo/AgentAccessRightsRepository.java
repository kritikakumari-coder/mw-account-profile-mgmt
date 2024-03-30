package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.AgentAccessRightsDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class AgentAccessRightsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final Class<AgentAccessRightsDTO> CLASS = AgentAccessRightsDTO.class;
	private static final String USER_ID = "userId";
	private static final String MODULE = "module";
	private static final String IS_ALLOWED = "isAllowed";

	public AgentAccessRightsDTO findByUserIdAndModule(String agentId, String module) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(MODULE, module, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_ACCESS_RIGHTS, criterias,
				null);
		return webClient.getFirstInstance(responseDto, CLASS);
	}

	public List<AgentAccessRightsDTO> findAllByUserId(String agentId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ALLOWED, true, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.AGENT_ACCESS_RIGHTS, criterias,
				null);
		return webClient.getInstances(responseDto, AgentAccessRightsDTO.class);
	}
	public ResponseDTO saveAll(List<AgentAccessRightsDTO> rightsList) {
		return webClient.saveCore(CoreAPIConstants.AGENT_ACCESS_RIGHTS+CoreAPIConstants.ALL, rightsList);

		
	}
}
