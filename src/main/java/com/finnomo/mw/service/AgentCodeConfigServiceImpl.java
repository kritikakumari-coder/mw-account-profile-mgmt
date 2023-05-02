package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.repo.AgentCodeConfigRepository;
import com.finnomo.mw.util.PageableUtils;
import com.finnomo.mw.util.ResponseDTOBuilder;

@Service
public class AgentCodeConfigServiceImpl implements AgentCodeConfigService {

	@Autowired
	private AgentCodeConfigRepository agentCodeConfigRepository;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private PageableUtils pageableUtils;

	@Override
	public ResponseDTO getAgentCodeConfig(HttpServletRequest request, Pageable pageable, AgentType agentType) {
		Page<AgentCodeConfig> page = null;
		List<AgentCodeConfig> agentCodeConfigList = null;

		if (pageable.getPageSize() != 1) {
			page = agentCodeConfigRepository.findAllByAgentType(agentType, pageable);
			agentCodeConfigList = page.getContent();
		} else
			agentCodeConfigList = agentCodeConfigRepository.findByAgentTypeOrderByAgentCode(agentType);

		if (CollectionUtils.isEmpty(agentCodeConfigList))
			return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		Map<String, Object> responseMap = new HashMap<>();
		responseMap.put("agentCodeList", agentCodeConfigList);

		if (page == null)
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap,
				pageableUtils.createPaginationDataObj(page));
	}

}
