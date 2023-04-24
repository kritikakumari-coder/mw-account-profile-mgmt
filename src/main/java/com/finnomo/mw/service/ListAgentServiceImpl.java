/**
 * 
 */
package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.constants.SwaggerConstants;
import com.finnomo.mw.dto.AgentDetailListDTO;
import com.finnomo.mw.dto.AgentListDTO;
import com.finnomo.mw.dto.ListAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerAgentCode;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.CustomerAgentCodeRepository;
import com.finnomo.mw.repo.ListAgentRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.PageableUtils;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Service
public class ListAgentServiceImpl implements ListAgentService<ListAgentDTO, ResponseDTO> {

	@Autowired
	OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	private ListAgentRepository listAgentRepository;
	
	@Autowired
	private CustomerAgentCodeRepository customerAgentCodeRepository;
	
	@Autowired
	private PageableUtils pageableUtils;
	
	@Autowired
	private WebClientUtility webclient;
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO listAgents(Pageable pageable, ListAgentDTO listAgentDTO, HttpServletRequest request) {

		Long requestId = Utility.getRequestId(request);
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
			agentList = webclient.getInstances(response, AgentDetail.class);
			List<AgentListDTO> resultList = new ArrayList<>();
			for(AgentDetail agent : agentList) {
				AgentListDTO list = new AgentListDTO();
				list.setAgentCode(agent.getAgentCode());
				list.setAgentName(agent.getAgentName());
				list.setMobile(agent.getMobile());
				resultList.add(list);
			}
			AgentDetailListDTO result = AgentDetailListDTO.builder().agentlist(resultList).build();
			response.setData(result);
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
	public ResponseDTO listAgents(Pageable pageable, String api, HttpServletRequest request) {
		try {
			log.info(ApplicationConstants.LOG_PREFIX + " getAllAgents", api, null);
			Page<CustomerAgentCode> page = null;
			List<CustomerAgentCode> customerAgentCodeList = null;

			if (pageable.getPageSize() != 1) {
				page = customerAgentCodeRepository.findAll(pageable);
				customerAgentCodeList = page.getContent();
			} else
				customerAgentCodeList = customerAgentCodeRepository.findByOrderByAgentCode();
			if (CollectionUtils.isEmpty(customerAgentCodeList))
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			else {
				HashMap<String, List<CustomerAgentCode>> responseMap = new HashMap<>();
				responseMap.put("agentCodeList", customerAgentCodeList);
				log.info(ApplicationConstants.LOG_PREFIX + " getAllAgents Customer Agents List Size :{} ", api,
						null, customerAgentCodeList.size());
				if (page == null)
					return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap);
				return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, responseMap,
						pageableUtils.createPaginationDataObj(page));
			}
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX_EXCEPTION + "getAllAgents: {}", api, null,
					e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

}
