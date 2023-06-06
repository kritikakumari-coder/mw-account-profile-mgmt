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
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.repo.AgentAccessRightsRepository;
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

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,
			Pageable pageable) {
		
		Long requestId = null;
		try {
			if(StringUtils.isBlank(fetchDto.getAgentId())) {
				log.error("Please provide correct agentId");
				return;
			}
			List<AgentAccessRightsDTO> rightList = new ArrayList<>();
			requestId = Utility.getRequestId(request);
			String agentId = fetchDto.getAgentId();
			log.info("Fetching agent access rights for requestId : {}, agent id : {}", requestId,agentId);
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			
			rightList = agentAccessRightsRepository.findAllByUserId(agentId);
			if(CollectionUtils.isEmpty(rightList)) {
				log.error("No rights present for agentId: {}",agentId);
			}
			orgMasterDataObject.setAccessRights(rightList);
			log.info("Fetching completed agent access rights for requestId : {}, agent id : {}", requestId,agentId);

		}
		catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}

}
