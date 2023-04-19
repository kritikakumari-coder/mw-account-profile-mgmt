package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentFetchServiceImpl implements FetchUserService{
	
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;
	
	@Autowired
	private AgentDetailRepository agentDetailsRepo;
	

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData) {
		Long requestId = 0l;
		try {
			requestId = Utility.getRequestId(request);
			log.info("Fetching agent details for requestId : {}, org id : {}, and email : {}", requestId,
					fetchDto.getOrganizationCode(), fetchDto.getEmailId());
			OrganizationDetails orgDetail = null;
			if ((StringUtils.isEmpty(fetchDto.getOrganizationCode()) && !StringUtils.isEmpty(fetchDto.getEmailId()))) {
				log.info("Fetching admin agent for org email : {}", fetchDto.getEmailId());
				orgDetail = organizationDetailsRepo.findByEmailId(fetchDto.getEmailId());
			}
			else {
				orgDetail = organizationDetailsRepo.findByOrgId(Long.valueOf(fetchDto.getOrganizationCode()));
			}
			if (orgDetail == null) {
				log.error("No organization found with org id : {}", fetchDto.getOrganizationCode());
			}
			
			List<AgentDetail> agentDetailList = new ArrayList<>();
			if(orgDetail !=null && !fetchDto.getEmailId().equals(orgDetail.getNotificationEmail())) {
				agentDetailList.add(agentDetailsRepo.findFirstByOrganisationIdAndEmailId(Long.valueOf(fetchDto.getOrganizationCode()), fetchDto.getEmailId()));
			}
			else if (orgDetail != null){
				agentDetailList.addAll(agentDetailsRepo.findAllByOrganizationId(String.valueOf(orgDetail.getOrgId())));
			}
			masterData.setAgentDetail(agentDetailList);
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}

}
