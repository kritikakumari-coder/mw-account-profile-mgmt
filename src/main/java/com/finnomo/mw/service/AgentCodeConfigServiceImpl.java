package com.finnomo.mw.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UploadAgentCodeDto;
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
		responseMap.put(ApplicationConstants.AGENT_CODE_LIST, agentCodeConfigList);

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
		if(agentCodeConfig != null) {
			agentCodeConfig = agentCodeConfigRepository.save(agentCodeConfig);
		}
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agentCodeConfig);
	}

	@Override
	public ResponseDTO saveAgentCodeConfig(HttpServletRequest request, AgentCodeConfigDto agentCodeConfigDto) {

		String agentCode = agentCodeConfigDto.getAgentCode();
		if (StringUtils.isBlank(agentCode))
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);

		AgentCodeConfig agentCodeConfig = agentCodeConfigRepository
				.findFirstByAgentCodeIgnoreCaseAndAgentType(agentCode, agentCodeConfigDto.getAgentType());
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
			AgentCodeConfig agent = agentCodeConfigRepository.findFirstByAgentCodeIgnoreCase(agentCode);
			if (agent == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agent);
		} catch (Exception e) {
			log.error("AgentCodeConfigService , error : {}", e.getLocalizedMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	@Override
	public ResponseDTO searchAgentCodeConfig(HttpServletRequest request, AgentType agentType, String searchText,
			Pageable pageable) {
//		for customer search via agentcode/distibutor
//		for merchant search via agentcode/mobile
		Page<AgentCodeConfig> page = null;
		if (StringUtils.isBlank(searchText)) {
			page = agentCodeConfigRepository.findAllByAgentType(agentType, pageable);
		} else if (AgentType.CUSTOMER.equals(agentType)) {
			page = agentCodeConfigRepository
					.findAllByAgentTypeAndAgentCodeContainingIgnoreCaseOrAgentTypeAndDistributorContainingIgnoreCase(
							agentType, searchText, agentType, searchText, pageable);
		} else if (AgentType.MERCHANT.equals(agentType)) {
			page = agentCodeConfigRepository
					.findAllByAgentTypeAndAgentCodeContainingIgnoreCaseOrAgentTypeAndMobileNumContainingIgnoreCase(
							agentType, searchText, agentType, searchText, pageable);
		} else
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);

		if (page == null || CollectionUtils.isEmpty(page.getContent()))
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		Map<String, Object> responseMap = new HashMap<>();
		responseMap.put(ApplicationConstants.AGENT_CODE_LIST, page.getContent());

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap,
				pageableUtils.createPaginationDataObj(page));
	}

	@Override
	public ResponseDTO deleteAgentCodeConfig(HttpServletRequest request, Long agentId) {
		Optional<AgentCodeConfig> agentCodeOptional = agentCodeConfigRepository.findById(agentId);
		if (!agentCodeOptional.isPresent()) {
			log.info("No agentCode config exist for agentId: {}", agentId);
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		agentCodeConfigRepository.delete(agentCodeOptional.get());
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	@Override
	public String getSampleData(HttpServletRequest request, AgentType agentType) {
		if (AgentType.CUSTOMER.equals(agentType)) {
			return ApplicationConstants.CUSTOMER_AGENT_CODE_HEADERS + "\n"
					+ "zubair.tazzamobiles,Mass Market,VFQ - Vendome Mall\n"
					+ "zubair.alkhozamatrading,Mass Market,VFQ - Vendome Mall\n"
					+ "zootalkmobile.01,Mass Market,VFQ - Vendome Mall\n"
					+ "zone.logic,Mass Market,VFQ - Vendome Mall\n";
		} else if (AgentType.MERCHANT.equals(agentType))
			return ApplicationConstants.MERCHANT_AGENT_CODE_HEADERS + "\n" + "AE001,Allied Enterprises,70650065,EBU\n"
					+ "AE002,Allied Enterprises,30050662,EBU\n" + "AE003,Allied Enterprises,30042798,EBU\n"
					+ "AE000,Allied Enterprises,77288718,EBU\n";
		throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
	}

	@Override
	public ResponseDTO saveAgentCodeConfigsViaFile(HttpServletRequest request, AgentType agentType,
			UploadAgentCodeDto uploadAgentCodeDto) {
		String ext = FilenameUtils.getExtension(uploadAgentCodeDto.getFile().getOriginalFilename());
		if (!ApplicationConstants.CSV.equalsIgnoreCase(ext))
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);

		if (AgentType.CUSTOMER.equals(agentType))
			return saveAgentCode(agentType, uploadAgentCodeDto, ApplicationConstants.CUSTOMER_AGENT_CODE_HEADERS,
					ApplicationConstants.NUMBER_OF_COLUMNS_CUSTOMER_AGENT);
		if (AgentType.MERCHANT.equals(agentType))
			return saveAgentCode(agentType, uploadAgentCodeDto, ApplicationConstants.MERCHANT_AGENT_CODE_HEADERS,
					ApplicationConstants.NUMBER_OF_COLUMNS_MERCHANT_AGENT);
		throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
	}

	private ResponseDTO saveAgentCode(AgentType agentType, UploadAgentCodeDto uploadAgentCodeDto, String headers,
			int headersCount) {
		try (BufferedReader bufferedReader = new BufferedReader(
				new InputStreamReader(uploadAgentCodeDto.getFile().getInputStream()))) {
			String line;
			Set<String> failedLines = new HashSet<>();

			if (Boolean.TRUE.equals(uploadAgentCodeDto.getIsHeader())) {
				line = bufferedReader.readLine();
				String[] data = line.split(ApplicationConstants.Delimiters.COMMA);
				if (data.length != headersCount || !line.equalsIgnoreCase(headers)) {
					return responseDTOBuilder.build(ResponseCodeConstant.INVALID_HEADERS);
				}
			}
			List<AgentCodeConfig> agentCodeConfigs = new ArrayList<>();
			while ((line = bufferedReader.readLine()) != null) {
				String[] data = line.split(ApplicationConstants.Delimiters.COMMA);
				if (data.length != headersCount) {
					log.error("line length is not {}, line: {}", ApplicationConstants.NUMBER_OF_COLUMNS_CUSTOMER_AGENT,
							line);
					failedLines.add(line);
					continue;
				}

				agentCodeConfigs.add(getAgentCodeFromLine(data, agentType));
			}
			// checking for duplicate agent codes
			Set<String> agentCodeSet = new HashSet<>();
			for (AgentCodeConfig config : agentCodeConfigs) {
				if (!agentCodeSet.add(config.getAgentCode())) {
					log.info("Duplicate agent code : {}", config.getAgentCode());
					return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
				}
			}

			agentCodeConfigRepository.saveAll(agentCodeConfigs);

			if (CollectionUtils.isEmpty(failedLines))
				return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE, failedLines);

		} catch (Exception e) {
			log.error("error while saving agentCodeConfigs: {}", e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE, e.getMessage());
		}
	}

	private AgentCodeConfig getAgentCodeFromLine(String[] data, AgentType agentType) {
		if (AgentType.CUSTOMER.equals(agentType))
			return AgentCodeConfig.builder().agentCode(data[0]).agentChannel(data[1]).distributor(data[2])
					.agentType(agentType).build();
		return AgentCodeConfig.builder().agentCode(data[0]).distributor(data[1]).mobileNum(data[2])
				.agentChannel(data[3]).agentType(agentType).build();
	}

}