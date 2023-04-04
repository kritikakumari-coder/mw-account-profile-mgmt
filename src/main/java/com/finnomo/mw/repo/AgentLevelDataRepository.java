package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class AgentLevelDataRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String URL = CoreAPIConstants.AGENT_LEVEL_DATA;
	private static final Class<AgentLevelDataDTO> CLASS = AgentLevelDataDTO.class;
	private static final String RECORD_ID = "recordId";

	public AgentLevelDataDTO findByTicketId(String ticketId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(RECORD_ID, ticketId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias, null);
		return webClient.getFirstInstance(responseDto, CLASS);
	}

	public AgentLevelDataDTO save(AgentLevelDataDTO agentLevelDataDTO) {
		return webClient.saveCore(URL, agentLevelDataDTO, CLASS);
	}

}
