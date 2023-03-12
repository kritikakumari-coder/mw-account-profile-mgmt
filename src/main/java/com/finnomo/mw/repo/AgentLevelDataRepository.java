package com.finnomo.mw.repo;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class AgentLevelDataRepository {

	@Autowired
	private WebClientUtility webClientUtility;

	public AgentLevelDataDTO save(AgentLevelDataDTO agentLevelDataDTO) {
		try {
			ResponseDTO responseDTO = webClientUtility.saveCore(CoreAPIConstants.AGENT_LEVEL_DATA, agentLevelDataDTO);
			Map<String, Object> map = (Map<String, Object>) responseDTO.getData();

			return webClientUtility.getAnInstance(map, AgentLevelDataDTO.class);
		} catch (JsonMappingException | InstantiationException | IllegalAccessException | IllegalArgumentException
				| InvocationTargetException | NoSuchMethodException | SecurityException e) {
			e.printStackTrace();
		}
		return null;

	}

}
