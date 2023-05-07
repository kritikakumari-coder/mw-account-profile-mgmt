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

	private static final String URL = CoreAPIConstants.AGENT_ACCESS_RIGHTS;
	private static final Class<AgentAccessRightsDTO> CLASS = AgentAccessRightsDTO.class;
	private static final String USER_ID = "userId";
	private static final String MODULE = "module";

	public AgentAccessRightsDTO findByUserIdAndModule(String agentId, String module) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(MODULE, module, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias, null);
		return webClient.getFirstInstance(responseDto, CLASS);
	}
}
