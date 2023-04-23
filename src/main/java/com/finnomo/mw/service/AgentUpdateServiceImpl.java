package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentCreateUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AgentUpdateServiceImpl implements AgentUpdateService {

	@Autowired
	private CustomerProfileRepository customerProfileRepo;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private AgentDetailRepository agentDetailRepository;
	
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;
	
	@Autowired
	private EngagementMasterService engagementMasterService;

	@Override
	public ResponseDTO updateAgent(HttpServletRequest request, AgentCreateUpdateDTO agentUpdateDto) {
		if (agentUpdateDto.getId() == null) {
			log.info("Agent ID {} not present in request", agentUpdateDto);
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT);
		}
		if (agentUpdateDto.getStoreId() != null) {
			CustomerProfile agentProfile = customerProfileRepo.findFirstByCustomerIdAndUserType(agentUpdateDto.getStoreId(),
					UserType.STORE);
			if (agentProfile != null) {
				agentUpdateDto.setStoreId(agentProfile.getReferenceId());
			}
		}
		AgentDetail profile = agentDetailRepository.findByCustomerId(agentUpdateDto.getId());
		if (profile != null) {
			profile = setUpdateValues(agentUpdateDto, profile);
			if (agentUpdateDto.getStoreId() != null) {
				log.info("{} - Fetching Store by Id: {}", agentUpdateDto.getStoreId());
				if (profile.getStoreId() == null) {
					log.error("store id for agent {} is not available.",profile.getStoreId());
					return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
				}
				profile.setStoreId(Long.parseLong(agentUpdateDto.getStoreId()));
			}
		}
		//if (agentUpdateDto.getOrganizationCode() != null) {
			log.info("Fetching Organisation by Id: {}", agentUpdateDto.getOrganizationCode());
			OrganizationDetails organization = organizationDetailsRepo.findByOrgId(Long.valueOf(agentUpdateDto.getOrganizationCode()));
			if (organization == null) {
				log.info("Organisation does not exist. -- Request Rejected!");
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			}
			if(profile != null) {
				profile.setOrganizationId(organization.getOrgId().toString());
			}
		//}
		Map<String, Object> updateParamMap = new HashMap<>();
		updateParamMap.put(ApplicationConstants.EMAIL, profile.getEmail());
		updateParamMap.put(ApplicationConstants.MOBILE, profile.getMobile());
		updateParamMap.put(ApplicationConstants.ORGANISATION_ID, profile.getOrganizationId());
		updateParamMap.put(ApplicationConstants.AGENT_NAME, profile.getAgentName());
		ResponseDTO updateResponse = agentDetailRepository.updateAgentProfile(profile.getAgentDetailId().toString(), updateParamMap);
		if(updateResponse.getStatusCode() >= ResponseCodeConstant.SUCCESS_CODE) {
			CustomerProfile agentNotificationProfile = CustomerProfile.builder().email(agentUpdateDto.getEmailId())
					.mobile(agentUpdateDto.getMsisdn()).customerId(agentUpdateDto.getId()).appLanguage("en").build();
			Map<String, String> map = new HashMap<>();
			map.put("customerName", profile.getAgentName());
			map.put("mobileNum", profile.getMobile());
			map.put("organization", organization.getTradeName());
			engagementMasterService.sendEmailSmsAsync(Utility.getRequestId(request), LanguagesEnum.valueOf(agentNotificationProfile.getAppLanguage()),
					EngagementConstants.SUCCESS_AGENT_UPDATE, agentNotificationProfile, map, ClickAction.UPDATE_AGENT);
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS);
		}
		return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
	}

	AgentDetail setUpdateValues(AgentCreateUpdateDTO updateValues, AgentDetail profile) {
		// Review needs to be done
//		profile.setUserType(!StringUtils.isEmpty(UserType.valueOf(updateValues.getAgentType()).name())
//				? UserType.valueOf(updateValues.getAgentType())
//				: profile.getUserType());
		profile.setEmail(
				!StringUtils.isEmpty(updateValues.getEmailId()) ? updateValues.getEmailId() : profile.getEmail());
		profile.setAgentName(!StringUtils.isEmpty(updateValues.getFirstName()) ? updateValues.getFirstName()
				: profile.getAgentName());
		profile.setMobile(
				!StringUtils.isEmpty(updateValues.getMsisdn()) ? updateValues.getMsisdn() : profile.getMobile());
		profile.setOrganizationId(
				!StringUtils.isEmpty(updateValues.getOrganizationCode()) ? updateValues.getOrganizationCode()
						: profile.getOrganizationId());
//		updateValues.getRoleType();
//		updateValues.getSiebelUsername();
//		updateValues.getStoreId();
		return profile;
	}

}
