/**
 * 
 */
package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.constants.SwaggerConstants;
import com.finnomo.mw.dto.ListAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentCodeConfigRepository;
import com.finnomo.mw.repo.ListAgentRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Service
public class ListAgentServiceImpl implements ListAgentService<ListAgentDTO, ResponseDTO> {

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	
	@Autowired
	OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	private ListAgentRepository listAgentRepository;
	
	@Autowired
	private AgentCodeConfigRepository agentCodeConfigRepo;

	@Override
	public ResponseDTO listAgents(Pageable pageable, ListAgentDTO listAgentDTO, HttpServletRequest request) {

		Long requestId = Utility.getRequestId(request);
		if(listAgentDTO == null || StringUtils.isEmpty(listAgentDTO.getOrgCode())) {
			return getAllAgents(pageable);
		}
		Channel channel = Utility.getChannel(request);
		ResponseDTO response = getAgents(pageable, listAgentDTO);
		log.info(APIConstants.AGENT_LIST, requestId, channel, response);
		return response;

	}

	public ResponseDTO getAgents(Pageable pageable, ListAgentDTO listAgentDTO) {
		ResponseDTO response = new ResponseDTO();
		List<AgentDetail> agentList = null;
		try {
			OrganizationDetails organizationDetailsDto = ObjectUtils.isNotEmpty(listAgentDTO.getOrgCode())
					? organizationDetailsRepository.findByOrgId(Long.valueOf(listAgentDTO.getOrgCode()))
					: null;
			if (ObjectUtils.isNotEmpty(listAgentDTO.getOrgCode()) && organizationDetailsDto == null) {
				return ResponseDTO.builder().data(agentList).message(ApplicationConstants.NO_DATA_FOUND)
						.status(ResponseConstant.SUCCESS).statusCode(ResponseCodeConstant.SUCCESS_CODE).build();

			}
			if (ObjectUtils.isNotEmpty(listAgentDTO.getOrgCode()) && ObjectUtils.isEmpty(pageable.getPageSize())
					&& ObjectUtils.isEmpty(pageable.getPageNumber())) {
				agentList = listAgentRepository.getAgentsByOrganization(organizationDetailsDto);
				response.setData(agentList);
			} else if (organizationDetailsDto != null) {
				response = listAgentRepository.getAgentsPageListByOrganization(listAgentDTO, pageable);

			} else if (ObjectUtils.isNotEmpty(listAgentDTO.getStartDate())
					&& ObjectUtils.isNotEmpty(listAgentDTO.getEndDate())) {
				response = listAgentRepository.getAgentsFromStartAndEndDate(listAgentDTO, pageable);

			} else if (ObjectUtils.isNotEmpty(listAgentDTO.getOrgType())) {
				agentList = listAgentRepository.getAgentOrgType(listAgentDTO.getOrgType().toUpperCase());
				if (agentList == null) {
					return ResponseDTO.builder().data(agentList).message(ApplicationConstants.NO_DATA_FOUND)
							.status(ResponseConstant.SUCCESS).statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
				}
				response = listAgentRepository.getAgentsPageListByOrganization(listAgentDTO, pageable);
			} else if (ObjectUtils.isNotEmpty(pageable.getPageSize())
					&& ObjectUtils.isNotEmpty(pageable.getPageNumber())) {
				response = listAgentRepository.getAgentsList(pageable);
			} else {
				agentList = listAgentRepository.getAgentsList();
				if (agentList == null) {
					return ResponseDTO.builder().data(agentList).message(ApplicationConstants.NO_DATA_FOUND)
							.status(ResponseConstant.SUCCESS).statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
				}
				response.setData(agentList);
			}
		} catch (Exception e) {
			log.info(LoggerConstants.ERORR_FETCHING_AGENTS_BY_ORGCODE, e.getMessage());
			response = ResponseDTO.builder().data(null).message(SwaggerConstants.FETCHED_AGENT_LIST_FAILURE)
					.status(ResponseConstant.FAILURE).statusCode(ResponseCodeConstant.FAILURE_CODE).build();
			return response;
		}
		return ResponseDTO.builder().data(response.getData()).pageData(response.getPageData())
				.message(SwaggerConstants.FETCHED_AGENT_LIST_SUCCESSFULLY).status(ResponseConstant.SUCCESS)
				.statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
	}
	
	@Override
	public ResponseDTO getAllAgents(Pageable pageable) {
		Pageable sortedByName = 
				  PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdTimestamp"));
		Page<AgentCodeConfig> customerAgentCodeList = agentCodeConfigRepo.findAll(sortedByName);
		log.info("Customer Agents List Size :{} ", customerAgentCodeList.getSize());
		return validateAgentList(customerAgentCodeList);
	}

	private ResponseDTO validateAgentList(Page<AgentCodeConfig> customerSalesAgents) {
		if (customerSalesAgents == null || customerSalesAgents.isEmpty())
			return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		else {
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, customerSalesAgents);
		}
	}

}
