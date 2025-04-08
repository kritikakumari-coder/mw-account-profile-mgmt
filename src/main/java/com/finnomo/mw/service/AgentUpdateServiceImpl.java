package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentUpdateReqDTO;
import com.finnomo.mw.dto.DeleteBOAgentDTO;
import com.finnomo.mw.dto.PendingTicketRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.dto.TicketCategoryInfo;
import com.finnomo.mw.dto.TicketCategoryResponseDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.dto.UpdateAssignedTicket;
import com.finnomo.mw.dto.UpdateAssignedTicketList;
import com.finnomo.mw.enums.AgentRoleLevel;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.TicketCategoryMapping;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.AgentDetail.AgentLevel;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.BulkUpdateTicketDTO;
import com.finnomo.mw.repo.CoreTicketServiceImpl;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.TicketCategoryDetailsRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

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
	private WebClientUtility webClient;
	
	@Autowired
	private AgentDetailRepository agentDetailsRepo;
	
	@Autowired
	private AgentAccessRightsRepo agentAccessRightsRepo;

	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;
	
	@Autowired
	private TicketDetailsRepository ticketDetailsRepo;
	
	@Autowired
	private TicketCategoryDetailsRepository ticketCategoryRepo;
	
	@Autowired
	private CoreTicketServiceImpl coreTicketService;

	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	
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
			if (!StringUtils.isEmpty(agentUpdateDto.getEmail())) {
				agentUser.setEmail(agentUpdateDto.getEmail());
				if (StringUtils.equals(profile.getEmail(), agentUpdateDto.getEmail()))
					agentUser.setUsername(agentUpdateDto.getEmail());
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
		updateParamMap.put(ApplicationConstants.ECR_AGENT_NAME, profile.getEcrAgentName());
		updateParamMap.put(ApplicationConstants.ID_TYPE, profile.getIdType());
		updateParamMap.put(ApplicationConstants.ID_NUMBER, profile.getIdNumber());


		log.info("updated map : {}", updateParamMap);

		ResponseDTO updateResponse = agentDetailRepository.updateAgentProfile(profile.getAgentDetailId().toString(),
				updateParamMap);
		if (updateResponse.getStatusCode() >= ResponseCodeConstant.SUCCESS_CODE) {
			CustomerProfile agentNotificationProfile = CustomerProfile.builder().email(agentUpdateDto.getEmail())
					.mobile(agentUpdateDto.getMobile()).customerId(agentUpdateDto.getAgentId()).appLanguage("en")
					.build();
			Map<String, String> map = new HashMap<>();
			map.put("customerName", profile.getAgentName());
			map.put("mobileNum", profile.getMobile());
			engagementMasterService.sendEmailSmsAsync(Utility.getRequestId(request),
					LanguagesEnum.valueOf(agentNotificationProfile.getAppLanguage()),
					EngagementConstants.SUCCESS_AGENT_UPDATE, agentNotificationProfile, map, ClickAction.UPDATE_AGENT);
			log.info("going to call registration to check and update entities at m2p.");
			webClient.checkAndUpdateM2PEntities(request,Long.valueOf(profile.getOrganizationId()));
			return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS,new Object[] {profile.getAgentName()});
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
				!StringUtils.isEmpty(updateValues.getEmail()) ? updateValues.getEmail() : profile.getEmail());
		profile.setAgentName(
				!StringUtils.isEmpty(updateValues.getFullName()) ? updateValues.getFullName() : profile.getAgentName());
		profile.setMobile(
				!StringUtils.isEmpty(updateValues.getMobile()) ? updateValues.getMobile() : profile.getMobile());
		profile.setAdditionalName(
				!StringUtils.isEmpty(updateValues.getSiebelUserName()) ? updateValues.getSiebelUserName()
						: profile.getAdditionalName());
		profile.setStoreId(updateValues.getStoreId() != null ? updateValues.getStoreId() : profile.getStoreId());
		profile.setIdType(ObjectUtils.defaultIfNull(updateValues.getIdType(), profile.getIdType()));
		profile.setIdNumber(StringUtils.defaultIfBlank(updateValues.getIdNumber(), profile.getIdNumber()));
		profile.setIdNumber(StringUtils.defaultIfBlank(updateValues.getEcrAgentName(), profile.getEcrAgentName()));

		return profile;
	}

	@SuppressWarnings("unused")
	@Override
	public ResponseDTO deleteAgent(HttpServletRequest request, DeleteBOAgentDTO agentUpdateDto) {

		log.info("starting to delete agent profile");
		List<String> agentIds = agentUpdateDto.getAgentIds();
		if (CollectionUtils.isEmpty(agentIds)) {
			log.info("no agentIds in the request");
			return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		ResponseDTO updateResponse = null;
		AgentDetail agentDetail = null;
		for (String agentId : agentIds) {
			agentDetail = agentDetailRepository.findByAgentId(Long.valueOf(agentId));
			if (agentDetail == null) {
				log.info("no agent-detail entry found for {}", agentId);
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			
			if(checkForOrgAdminAgentBasedOnMobile(agentDetail.getCustomerId(),agentDetail.getMobile()))
					return responseDTOBuilder.build(ResponseCodeConstant.CANNOT_DELETE_ADMIN_AGENT);
			SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
					.categoryType("ALL")
					.viewType("deleteAgent")
					.ticketStatus(ApplicationConstants.PENDING_STATUS).techUserId(agentDetail.getAgentDetailId()).build();
		
			
			
			log.info("Checking pending tickets for agent id : {}", agentDetail.getAgentDetailId());

			List<TicketDetailsModel> ticketList = ticketDetailsRepo.searchTickets(searchTicketDto);
			if (!ticketList.isEmpty()) {
				Map<Long, String> ticketCategoryMap = ticketList.stream()
						.collect(Collectors.toMap(TicketDetailsModel::getTicketCategoryId, ticket -> {
							if (ticket.getModuleName() != null && !ticket.getModuleName().isEmpty()) {
								return ticket.getModuleName();
							} else {
								String ticketCategory = ticket.getTicketCategory();
								while (true) {
									try {
										return TicketCategoryMapping.valueOf(ticketCategory.toUpperCase()).getValue();
									} catch (IllegalArgumentException e) {
										int spaceIndex = ticketCategory.indexOf(' ');
										if (spaceIndex != -1) {
											ticketCategory = ticketCategory.substring(0, spaceIndex) + "_"
													+ ticketCategory.substring(spaceIndex + 1);
										} else {
											break;
										}
									}
								}
								return ticketCategory;
							}
						}, (existing, replacement) -> existing));


				ticketCategoryMap.forEach(
						(key, value) -> log.info("TicketCategoryId: " + key + ", RequiredRights: " + value));
				Pageable pageable = PageRequest.of(0, 100);
				log.info("agentdetailsid : {} , customer id : {}",agentDetail.getAgentDetailId(), agentDetail.getCustomerId());
				ResponseDTO responseDTO = agentDetailsRepo.findAllByCustomerIdAndAgentLevelIn(
						agentDetail.getCustomerId(), Arrays.asList(AgentLevel.L2, AgentLevel.BOTH),
						pageable);
				List<AgentDetail> agentDetailList = new ArrayList<>();
				if(null != responseDTO) {
					agentDetailList = webClient.getInstances(responseDTO, AgentDetail.class);
				}
				
				PendingTicketRequestDTO pendingTicketDTO = new PendingTicketRequestDTO();
				List<TicketCategoryResponseDTO> pendingResponse = new ArrayList<>();
				for (Map.Entry<Long, String> entry : ticketCategoryMap.entrySet()) {
				    Long ticketSubCategoryId = entry.getKey();
				    String requiredRights = entry.getValue();
				    TicketCategoryResponseDTO response = TicketCategoryResponseDTO.builder().build();
				    TicketCategoryInfo ticketSubCategory = ticketCategoryRepo.findByTicketCategory(String.valueOf(ticketSubCategoryId));
				    response.setTicketSubCategory(ticketSubCategory);
				    response.setModuleName(requiredRights.replace("_", " "));
				    if(!ObjectUtils.isEmpty(ticketSubCategory) && null != ticketSubCategory.getTicketParentCategoryId()) {
				    	TicketCategoryInfo ticketParentCategory = ticketCategoryRepo.findByTicketCategory(String.valueOf(ticketSubCategory.getTicketParentCategoryId()));
				    	response.setTicketCategory(ticketParentCategory);
				    }
				    List<AgentDetail> availableAgentList = new ArrayList<>();
				    for(AgentDetail agent : agentDetailList) {
				    	log.info("Fetching agent access rights for agent id : {} and rights name : {}",agent.getAgentDetailId(), requiredRights);
				    	AgentAccessRights agentRights = agentAccessRightsRepo.findByUserIdAndModuleIgnoreCase(String.valueOf(agent.getAgentDetailId()), requiredRights);
				    	if(null != agentRights && !agentRights.getUserId().equals(agentId)) {
				    		log.info("Rights available for agent id : {}", agent.getAgentDetailId());
				    		availableAgentList.add(agent);
				    	}
				    }
				    response.setAvailableAgentList(availableAgentList);
				    pendingResponse.add(response);
				}
				pendingTicketDTO.setPendingTicketResponse(pendingResponse);
				return responseDTOBuilder.build(ResponseCodeConstant.CANNOT_DELETE_AGENT,pendingTicketDTO);
			}
			updateResponse = deleteAgent(agentDetail);
			if(ResponseCodeConstant.FAILURE_CODE==updateResponse.getStatusCode()) 
				return updateResponse;
			log.info("agent marked inactive");
		}
		return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS,new Object[] {agentDetail!= null ? agentDetail.getAgentName() : null});
	}

	@Override
	public ResponseDTO updateTicketAndDeleteAgent(HttpServletRequest request, UpdateAssignedTicketList agentUpdateDto) {
		ResponseDTO responseDTO = null;
		BulkUpdateTicketDTO ticketUpdateList = BulkUpdateTicketDTO.builder().build();
		Long agentId = Utility.getAgentId(request);
		List<TicketDTO> updateList = new ArrayList<>();
		try {
			if(!agentUpdateDto.getUpdateAgentList().isEmpty()){
				for(UpdateAssignedTicket updateAgent : agentUpdateDto.getUpdateAgentList()) {
					ArrayList<Long> ticketCategory = new ArrayList<>(Collections.singletonList(Long.valueOf(updateAgent.getTicketSubCategoryId())));
					if(!ticketCategory.isEmpty()) {
						log.info("Checking pending tickets for agent id : {}", updateAgent.getOldAgentId());
						SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
								.ticketCategoryIds(ticketCategory)
								.ticketStatus(ApplicationConstants.PENDING_STATUS).techUserId(Long.valueOf(updateAgent.getOldAgentId())).build();
						List<TicketDetailsModel> ticketList = ticketDetailsRepo.searchTickets(searchTicketDto);
						for (TicketDetailsModel ticketEntity : ticketList) {
							TicketDTO ticketDTO = TicketDTO.builder().ticketId(ticketEntity.getTicketId())
									.techUserId(String.valueOf(agentId))
									.assignTo(Long.valueOf(updateAgent.getNewAgentId())).build();
							updateList.add(ticketDTO);
						}
						
					}
				}
				ticketUpdateList.setUserTicketListDTO(updateList);
				responseDTO = coreTicketService.updateBulkTicket(ticketUpdateList);
				if(responseDTO.getStatusCode() >= ResponseCodeConstant.SUCCESS_CODE) {
					ArrayList<String> arrayList = new ArrayList<>(Collections.singletonList(agentUpdateDto.getUpdateAgentList().get(0).getOldAgentId()));
					DeleteBOAgentDTO agentDeleteDto = DeleteBOAgentDTO.builder().agentIds(arrayList).build();
					return deleteAgent(request, agentDeleteDto);
				}
				else {
					return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
				}
				
			}
			else {
				return responseDTOBuilder.build(ResponseCodeConstant.AGENT_UPDATE_SUCCESS,new Object[] {ApplicationConstants.AGENTS});
			}
		}
		catch(Exception e) {
			log.error("Error occured while updating assigned ticket to agent id : {}, error: {}", agentUpdateDto, ExceptionUtils.getStackTrace(e));
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private boolean checkForOrgAdminAgentBasedOnMobile(Long customerId , String agentMobile) {
		return Optional.ofNullable(organizationDetailsRepository.findByOrgIdAndAgentMobile(customerId, agentMobile)).isPresent();		
	}
	
	private ResponseDTO deleteAgent(AgentDetail agentDetail) {
		Map<String, Object> updateParamMap = new HashMap<>();
		updateParamMap.put(ApplicationConstants.IS_DELETED, Boolean.TRUE);
		try {
			log.info("fetching user detail for agent : {}", agentDetail);
			UserDetail userDetail = userDetailRepository.findByCustomerIdAndEmailIgnoreCase(agentDetail.getCustomerId(),
					agentDetail.getEmail());
			if (userDetail != null) {
				log.info("user detail found for agent");
				userDetail.setDeleted(true);
				userDetailRepository.save(userDetail);
				
				log.info("user detail marked inactive, fetching auth");
				CustomerAuth auth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
				if (auth != null) {
					auth.setDeleted(true);
					auth.setIsEnabled(false);
					customerAuthRepository.save(auth);
					log.info("auth marked inactive");
				}

			}

			return agentDetailRepository.updateAgentProfile(String.valueOf(agentDetail.getAgentDetailId()),
					updateParamMap);
		} catch (Exception e) {
			log.info("error in deleting agent profile : {}", e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
		}

	}

}
