/**
 * 
 */
package com.finnomo.mw.fetch.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.AgentAccessRightsDTO;
import com.finnomo.mw.dto.DefaultAccessRights;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.DefaultAccessRightsRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Component
public class FetchAgentAccessRights implements FetchUserService {

	@Autowired
	private AgentAccessRightsRepository agentAccessRightsRepository;
	@Autowired
	private DefaultAccessRightsRepository defaultAccessRightsRepo;
	@Autowired
	private AgentDetailRepository agentDetailsRepo;


	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,
			Pageable pageable) {
		
		Long requestId = null;
		try {
			if(StringUtils.isBlank(fetchDto.getAgentId())) {
				log.error("Please provide correct agentId");
				return;
			}
			requestId = Utility.getRequestId(request);
			String agentId = fetchDto.getAgentId();
			log.info("Fetching agent access rights for requestId : {}, agent id : {}", requestId,agentId);
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			
			List<AgentAccessRightsDTO> rightList = agentAccessRightsRepository.findAllByUserId(agentId);
			if(CollectionUtils.isEmpty(rightList)) {
				
				log.info("No rights present for agentId: {} creating new rights",agentId);
				if(StringUtils.isNotBlank(agentId)) {
					rightList = addAgentAccessRights(Long.valueOf(agentId));
				}
			}
			orgMasterDataObject.setAccessRights(rightList);
			log.info("Fetching completed agent access rights for requestId : {}, agent id : {}", requestId,agentId);

		}
		catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}
	
	private List<AgentAccessRightsDTO> addAgentAccessRights(Long agentId) {
		
		List<AgentAccessRightsDTO> rightsList = new ArrayList<>();
		AgentDetail agentDetail = agentDetailsRepo.findByAgentId(agentId);
		if(agentDetail == null) return rightsList;
		log.info("Found agent for agent id : {}",agentId);
		// adding rights for migrated agents
		List<DefaultAccessRights> defaultRights = null;
		String agentSubType = agentDetail.getAgentRole();
		if (StringUtils.isNotBlank(agentSubType)) {
			defaultRights = defaultAccessRightsRepo.findByUserType(agentSubType);
		}

		if (defaultRights == null) {
			log.info("no access rights for  agent");
			return rightsList;
		}

		
		for (DefaultAccessRights rights : defaultRights) {
			AgentAccessRightsDTO walletRight = AgentAccessRightsDTO.builder().parentModule(rights.getRightParent())
					.module(rights.getRightName())
					.isAllowed(Boolean.valueOf(StringUtils.equals(rights.getGiven(), "1")))
					.makerChecker(rights.getMakerChecker()).userId(agentDetail.getAgentDetailId())
					.build();
			rightsList.add(walletRight);
		}
		agentAccessRightsRepository.saveAll(rightsList);
		log.info("added access rights for agent");
		return rightsList;


	}

}
