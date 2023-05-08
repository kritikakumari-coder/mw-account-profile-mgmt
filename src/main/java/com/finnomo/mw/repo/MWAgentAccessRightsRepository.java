package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class MWAgentAccessRightsRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String URL = CoreAPIConstants.AGENT_ACCESS;
	private static final String USER_ID = "userId";
	private static final String MODULE = "module";

	public AgentAccessRights findByUserIdAndModuleIgnoreCase(String module, String userId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_ID, userId, SearchOperation.EQUAL),
				new SearchCriteria(MODULE, module, SearchOperation.EQUAL_IGNORE_CASE));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias, null);

		return webClient.getFirstInstance(responseDto, AgentAccessRights.class);
	}

}