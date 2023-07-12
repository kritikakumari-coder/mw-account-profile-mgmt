package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentCodeConfigRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.PageableUtils;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AgentCodeConfigServiceImpl implements AgentCodeConfigService {

	@Autowired
	private AgentCodeConfigRepository agentCodeConfigRepository;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private PageableUtils pageableUtils;

	@Autowired
	private CustomerProfileRepository customerProfileRepo;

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
	@Override
	public ResponseDTO updateAgentCodeConfig(HttpServletRequest request, AgentCodeConfigDto agentCodeConfigDto) {
		Long agentId = agentCodeConfigDto.getAgentId();
		ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_REQUEST_CODE);
		log.info("agentId: {}", agentId);

		Optional<AgentCodeConfig> agentCodeConfigOpt = agentCodeConfigRepository.findById(agentId);
		AgentCodeConfig agentCodeConfig = agentCodeConfigOpt.isPresent() ? agentCodeConfigOpt.get() : null;
		ValidatorUtility.isNotNull(agentCodeConfig, ResponseCodeConstant.INVALID_REQUEST_CODE);

		NonNullBeanUtil.copyProperties(agentCodeConfigDto, agentCodeConfig);
		agentCodeConfig = agentCodeConfigRepository.save(agentCodeConfig);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agentCodeConfig);
	}

	@Override
	public ResponseDTO saveAgentCodeConfig(HttpServletRequest request, AgentCodeConfigDto agentCodeConfigDto) {

		String agentCode = agentCodeConfigDto.getAgentCode();
		if (StringUtils.isBlank(agentCode))
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);

		AgentCodeConfig agentCodeConfig = agentCodeConfigRepository.findByAgentCodeIgnoreCaseAndAgentType(agentCode,
				agentCodeConfigDto.getAgentType());
		ValidatorUtility.isNull(agentCodeConfig, ResponseCodeConstant.INVALID_AGENT_CODE);

		agentCodeConfig = AgentCodeConfig.builder().agentCode(agentCode).agentType(agentCodeConfigDto.getAgentType())
				.mobileNum(agentCodeConfigDto.getMobileNum()).agentChannel(agentCodeConfigDto.getAgentChannel())
				.distributor(agentCodeConfigDto.getDistributor()).build();
		agentCodeConfig = agentCodeConfigRepository.save(agentCodeConfig);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agentCodeConfig);
	}

	@Override
	public ResponseDTO getAgentCodeConfigDetails(HttpServletRequest request) {

		Long customerId = Utility.getCustomerId(request);
		CustomerProfile orgDetail = null;

		try {
			if (customerId == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			orgDetail = customerProfileRepo.findByCustomerId(customerId);
			if (orgDetail == null || orgDetail.getAgentCode() == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			String agentCode = orgDetail.getAgentCode();
			log.info(this.getClass().getSimpleName() + " get() agentCode: {}", orgDetail.getAgentCode());
			AgentCodeConfig agent = agentCodeConfigRepository.findByAgentCode(agentCode);
			if (agent == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agent);
		} catch (Exception e) {
			log.error("AgentCodeConfigService , error : {}", e.getLocalizedMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

}
