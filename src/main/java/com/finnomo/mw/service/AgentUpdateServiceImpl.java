package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentUpdateReqDTO;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.AgentRoleLevel;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.AgentDetail.AgentLevel;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.UserDetailRepository;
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
	private EngagementMasterService engagementMasterService;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Override
	public ResponseDTO updateAgent(HttpServletRequest request, AgentUpdateReqDTO agentUpdateDto) {
		if (agentUpdateDto.getAgentId() == null) {
			log.info("Agent ID {} not present in request", agentUpdateDto);
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT);
		}

		if (agentUpdateDto.getStoreId() != null) {
			CustomerProfile agentProfile = customerProfileRepo.findByCustomerIdAndUserType(agentUpdateDto.getStoreId(),
					UserType.STORE);
			if (agentProfile != null) {
				agentUpdateDto.setStoreId(agentProfile.getCustomerId());
			}
		}
		AgentDetail profile = agentDetailRepository.findByAgentId(agentUpdateDto.getAgentId());

		if (profile == null) {
			log.info("Agent ID is not present in system");
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_ID_NOT_PRESENT);
		}
		UserDetail agentUser = userDetailRepository.findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(
				Long.valueOf(profile.getOrganizationId()), profile.getEmail(), profile.getMobile());
		if (agentUser != null) {
			if (!StringUtils.isEmpty(agentUpdateDto.getEmailId())) {
				agentUser.setEmail(agentUpdateDto.getEmailId());
				if (StringUtils.equals(profile.getEmail(), agentUpdateDto.getEmailId()))
					agentUser.setUsername(agentUpdateDto.getEmailId());
			}
			if (!StringUtils.isEmpty(agentUpdateDto.getMobile())) {
				agentUser.setMobile(agentUpdateDto.getMobile());
				if (agentUser.getUsername().equals(profile.getMobile()))
					agentUser.setUsername(agentUpdateDto.getMobile());
			}
			userDetailRepository.save(agentUser);
		}
		log.info("setting updated values");
		profile = setUpdateValues(agentUpdateDto, profile);
		if (agentUpdateDto.getStoreId() != null) {
			log.info("{} - Fetching Store by Id: {}", agentUpdateDto.getStoreId());
			if (profile.getStoreId() == null) {
				log.error("store id for agent {} is not available.", profile.getStoreId());
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			}
			profile.setStoreId(agentUpdateDto.getStoreId());
		}

		log.info("setting updated map");

		Map<String, Object> updateParamMap = new HashMap<>();
		updateParamMap.put(ApplicationConstants.AGENT_LEVEL, profile.getAgentLevel());
		updateParamMap.put(ApplicationConstants.AGENT_ROLE, profile.getAgentRole());
		updateParamMap.put(ApplicationConstants.AGENT_NAME, profile.getAgentName());
		updateParamMap.put(ApplicationConstants.EMAIL, profile.getEmail());
		updateParamMap.put(ApplicationConstants.AGENT_NAME, profile.getAgentName());
		updateParamMap.put(ApplicationConstants.MOBILE, profile.getMobile());
		updateParamMap.put(ApplicationConstants.AGENT_ADDITIONAL_NAME, profile.getAdditionalName());
		updateParamMap.put(ApplicationConstants.STORE_ID, profile.getStoreId());
		updateParamMap.put(ApplicationConstants.CREATED_BY, profile.getCreatedBy());

		log.info("updated map : {}", updateParamMap);

		ResponseDTO updateResponse = agentDetailRepository.updateAgentProfile(profile.getAgentDetailId().toString(),
				updateParamMap);
		if (updateResponse.getStatusCode() >= ResponseCodeConstant.SUCCESS_CODE) {
			CustomerProfile agentNotificationProfile = CustomerProfile.builder().email(agentUpdateDto.getEmailId())
					.mobile(agentUpdateDto.getMobile()).customerId(agentUpdateDto.getAgentId()).appLanguage("en")
					.build();
			Map<String, String> map = new HashMap<>();
			map.put("customerName", profile.getAgentName());
			map.put("mobileNum", profile.getMobile());
			engagementMasterService.sendEmailSmsAsync(Utility.getRequestId(request),
					LanguagesEnum.valueOf(agentNotificationProfile.getAppLanguage()),
					EngagementConstants.SUCCESS_AGENT_UPDATE, agentNotificationProfile, map, ClickAction.UPDATE_AGENT);
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS);
		}
		return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
	}

	AgentDetail setUpdateValues(AgentUpdateReqDTO updateValues, AgentDetail profile) {
		if (updateValues.getAgentRole() != null) {
			String level = AgentRoleLevel.valueOf(updateValues.getAgentRole().toUpperCase()).getValue();
			profile.setAgentLevel(level != null ? AgentLevel.valueOf(level) : profile.getAgentLevel());
		}

		profile.setAgentRole(!StringUtils.isEmpty(updateValues.getAgentRole()) ? updateValues.getAgentRole()
				: profile.getAgentRole());
		profile.setEmail(
				!StringUtils.isEmpty(updateValues.getEmailId()) ? updateValues.getEmailId() : profile.getEmail());
		profile.setAgentName(
				!StringUtils.isEmpty(updateValues.getFullName()) ? updateValues.getFullName() : profile.getAgentName());
		profile.setMobile(
				!StringUtils.isEmpty(updateValues.getMobile()) ? updateValues.getMobile() : profile.getMobile());
		profile.setAdditionalName(
				!StringUtils.isEmpty(updateValues.getSiebelUsername()) ? updateValues.getSiebelUsername()
						: profile.getAdditionalName());
		profile.setStoreId(updateValues.getStoreId() != null ? updateValues.getStoreId() : profile.getStoreId());
		return profile;
	}

	@Override
	public ResponseDTO deleteAgent(HttpServletRequest request, DeleteBOAgentDTO agentUpdateDto) {

		log.info("starting to delete agent profile");
		List<String> agentIds = agentUpdateDto.getAgentIds();
		if (CollectionUtils.isEmpty(agentIds)) {
			log.info("no agentIds in the request");
			return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		ResponseDTO updateResponse = null;
		for (String agentId : agentIds) {
			AgentDetail agentDetail = agentDetailRepository.findByAgentId(Long.valueOf(agentId));
			if (agentDetail == null) {
				log.info("no agent-detail entry found for {}", agentId);
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
//			CustomerAuth customerAuth = customerAuthRepository.findByCustomerId(Long.valueOf(agentId));
//			if(customerAuth == null) {
//				log.info("no customer-auth entry found for {}",agentId);
//				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
//			}
//			UserDetail userDetail = userDetailRepository.findFirstByCustomerId(Long.valueOf(agentId));
//			if(userDetail == null) {
//				log.info("no user-detail entry found for {}",agentId);
//				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
//			}
			Map<String, Object> updateParamMap = new HashMap<>();
			updateParamMap.put("isDeleted", 1);
			try {
				updateResponse = agentDetailRepository.updateAgentProfile(agentDetail.getAgentDetailId().toString(),
						updateParamMap);
//				updateResponse = userDetailRepository.update(updateParamMap, userDetail);
//				updateResponse = customerAuthRepository.update(updateParamMap, customerAuth);
			} catch (Exception e) {
				// TODO: handle exception
				log.info("error in deleting agent profile : {}", e.getMessage());
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			}
		}
		return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS);
	}

}
