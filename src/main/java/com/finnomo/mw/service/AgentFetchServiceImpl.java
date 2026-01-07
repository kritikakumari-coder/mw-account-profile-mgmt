package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.AgentLevelDataResponseDTO;
import com.finnomo.mw.dto.FetchAgentDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.AgentDetail.AgentLevel;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentFetchServiceImpl implements FetchUserService {

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;

	@Autowired
	private AgentDetailRepository agentDetailsRepo;

	@Autowired
	private CustomerProfileRepository customerProfileRepo;

	@Autowired
	private AgentLevelDataRepository agentLevelDataRepo;

	@Autowired
	private CustomerAuthRepository customerAuthRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private WebClientUtility webClient;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,
			Pageable pageable) {
		Long requestId = Utility.getRequestId(request);
		OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		OrganizationDetails orgDetail = null;
		List<AgentDetail> agentDetailList = new ArrayList<>();
		try {
			requestId = Utility.getRequestId(request);
			String customerId = fetchDto.getOrganizationId();
			log.info("Fetching agent details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			
			if (fetchDto.getOrganizationId() != null && fetchDto.getAgentLevel() != null) {
				log.info("fetching agent of a organizationId: {} of type: {}", fetchDto.getOrganizationId(),
						fetchDto.getAgentLevel());
				getAllAgentsOfOrgOfType(fetchDto, orgMasterDataObject, pageable);
				return;
			}
			
			ResponseDTO responseDto = null;
			if ((customerId == null && !StringUtils.isEmpty(fetchDto.getEmailId()))) {
				log.info("Fetching admin agent for org email : {}", fetchDto.getEmailId());
				orgDetail = organizationDetailsRepo.findByEmailId(fetchDto.getEmailId());
			} else if (customerId != null) {
				orgDetail = organizationDetailsRepo.findByOrgId(Long.valueOf(customerId));
			}
			if (orgDetail == null && (customerId == null && StringUtils.isEmpty(fetchDto.getEmailId()))) {
				if (StringUtils.isNotBlank(fetchDto.getSearchText())) {
					responseDto = agentDetailsRepo.findAllBySearchText(fetchDto.getSearchText(), pageable);

				} else
					responseDto = agentDetailsRepo.findAllActiveAgents(pageable);
				agentDetailList = webClient.getInstances(responseDto, AgentDetail.class);
			} else if (orgDetail == null) {
				log.error("No organization found with org id : {}", customerId);

			}

			if ((orgDetail != null && fetchDto.getEmailId() != null)
					&& StringUtils.equals(fetchDto.getEmailId(), orgDetail.getNotificationEmail())) {
				log.info("Fetching admin agent for org email : {} , notification email: {}", fetchDto.getEmailId(),
						orgDetail.getNotificationEmail());
				agentDetailList
						.add(agentDetailsRepo.findFirstByOrganisationIdAndEmailId(Long.valueOf(customerId),
								fetchDto.getEmailId()));
			} else if (orgDetail != null) {

				if (StringUtils.isBlank(fetchDto.getSearchText())) {
					responseDto = agentDetailsRepo.findAllByOrganizationId(String.valueOf(orgDetail.getOrgId()),
							pageable);
				} else {
					responseDto = agentDetailsRepo.findAllBySearchTextAndOrgId(fetchDto.getSearchText(),
							String.valueOf(orgDetail.getOrgId()), pageable);
				}
				agentDetailList = webClient.getInstances(responseDto, AgentDetail.class);
			}
			addAdditionalParameters(agentDetailList);
			orgMasterDataObject.setAgentDetail(agentDetailList);
			orgMasterDataObject.setPageData(responseDto != null ? responseDto.getPageData() : null);
		} catch (Exception e) {
			orgMasterDataObject.setAgentDetail(agentDetailList);
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}
	}

	private void getAllAgentsOfOrgOfType(FetchDto fetchDto, OrganizationFetchMasterDataObject orgMasterDataObject,
			Pageable pageable) {
		ResponseDTO responseDTO = null;

		if (fetchDto.getUserSubType() == null && fetchDto.getSearchText() != null) {
			responseDTO = agentDetailsRepo.findAllByCustomerIdAndSearchTextAndAgentLevelIn(
					Long.valueOf(fetchDto.getOrganizationId()),fetchDto.getSearchText(),
					Arrays.asList(fetchDto.getAgentLevel(), AgentLevel.BOTH),
					pageable);
		} else {
			if (fetchDto.getUserSubType() == null) {
				responseDTO = agentDetailsRepo.findAllByCustomerIdAndAgentLevelIn(
						Long.valueOf(fetchDto.getOrganizationId()),
						Arrays.asList(fetchDto.getAgentLevel(), AgentLevel.BOTH),
						pageable);
			} else {
				responseDTO = agentDetailsRepo.findAllByCustomerIdAndUserSubTypeAndAgentLevelIn(
						Long.valueOf(fetchDto.getOrganizationId()), fetchDto.getUserSubType(),
						Arrays.asList(fetchDto.getAgentLevel(), AgentLevel.BOTH),
						pageable);
			}
		}
		log.info("response fetched from core");
		List<AgentDetail> agentDetailList = webClient.getInstances(responseDTO, AgentDetail.class);
		log.info("agentDetail List size: {}", agentDetailList.size());
		orgMasterDataObject.setAgentDetail(agentDetailList);
		orgMasterDataObject.setPageData(responseDTO != null ? responseDTO.getPageData() : null);
		log.info("data added");
	}

	private void addAdditionalParameters(List<AgentDetail> agentDetailList) {
		if (CollectionUtils.isNotEmpty(agentDetailList)) {
			for (AgentDetail agentdetail : agentDetailList) {
				log.info("Fetching additional Details for agent with agentDetailId: {}",
						agentdetail.getAgentDetailId());
				Long customerId = agentdetail.getOrganizationId() != null
						? Long.valueOf(agentdetail.getOrganizationId())
						: null;
				Optional.ofNullable(userDetailRepository.findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(customerId,
						agentdetail.getMobile(), agentdetail.getEmail())).ifPresent(agent -> {
							log.info("userdetailid : {} : {}", agent.getUsername(), agent.getUserDetailId());
							Optional.ofNullable(customerAuthRepository.findByUserDetailId(agent.getUserDetailId()))
									.ifPresent(auth -> {
										String agentStatus = getAgentStatus(auth);
										agentdetail.setAgentStatus(agentStatus);
										String lockType=getLockType(auth);
										agentdetail.setLockType(lockType);
										log.info("lockType : {}", lockType);
										agentdetail.setLastLogin(auth.getCustomerLastLoginDateTime());
									});
						});

				if (agentdetail.getStoreId() != null) {
					Optional.ofNullable(customerProfileRepo.findByCustomerId(agentdetail.getStoreId()))
							.ifPresent(store -> agentdetail.setStoreName(store.getFullName()));
				}
				if (agentdetail.getAgentStatus() == null) {
					agentdetail.setAgentStatus("INACTIVE");
				}

			}

		}

	}

	private String getAgentStatus(CustomerAuth auth) {
		String agentStatus = null;
		if (ApplicationConstants.TEMPORARY_LOCK_TYPE.equals(auth.getAccountLockType())) {
			agentStatus = ApplicationConstants.INACTIVE_TEMP_LOCK;
		} else {
			agentStatus = Boolean.TRUE.equals(auth.getIsEnabled()) ? "ACTIVE" : "INACTIVE";
		}

		return agentStatus;
	}
	private String getLockType(CustomerAuth auth) {
		if(ApplicationConstants.TEMPORARY_LOCK_TYPE.equals(auth.getAccountLockType())) {
			return "TEMP LOCK";
		}if(ApplicationConstants.PERMANENT_LOCK_TYPE.equals(auth.getAccountLockType())) {
			return "PERM LOCK";
		}
			return null;
	}

	public ResponseDTO getAgentData(HttpServletRequest request, FetchAgentDTO agentDTO, String api) {

		if (agentDTO.getTicketId() != null && agentDTO.getTicketId() != 0) {
			log.info("searching by ticket Id: {}", agentDTO.getTicketId());
			return getAgentLeveDataFromTicketId(agentDTO.getTicketId());
		}

		Long requestId = Utility.getRequestId(request);
		try {
			requestId = Utility.getRequestId(request);
			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.REQUEST_LOG_SAVED_FOR_MOBILE, api, requestId,
					null, agentDTO.getMobile());

			AgentDetail profile = agentDetailsRepo.findByMobile(agentDTO.getMobile());
			if (profile == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);

			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.REQUEST_LOG_SAVED_FOR_MOBILE, api, requestId,
					profile.getAgentDetailId());

			AgentLevelDataDTO agentLevelData = agentLevelDataRepo
					.findAllByCustomerIdAndRecordIdAndModuleOrderByCreationDateTimeDesc(profile.getCustomerId(),
							agentDTO.getRecordId().toString(), agentDTO.getRequestType());

			if (agentLevelData == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);

			AgentLevelDataResponseDTO agentData = AgentLevelDataResponseDTO.builder().agentData(agentLevelData).build();
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agentData);

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + LoggerConstants.UPDATING_KYC_DATA_ENCOUNTERED_ERRORS, api,
					requestId, null, e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	public ResponseDTO getAgentDetails(HttpServletRequest request, String agentId) {
		Long requestId = Utility.getRequestId(request);
		try {
			log.info("Fetching agent id for request id : {}", requestId);
			AgentDetail data = agentDetailsRepo.findByAgentId(Long.valueOf(agentId));
			if (data == null) {
				log.info("No agent details for agent ID : {}\", agentId");
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, data);
		} catch (Exception e) {
			log.error("Error occured while fetching agent details for agent ID : {}", agentId);
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO getAgentLeveDataFromTicketId(Long ticketId) {

		log.info("searching for ticketId: {}", ticketId);
		TicketDTO ticket = webClient.getTicketDetails(CoreAPIConstants.VIEW_TICKET, ticketId, TicketDTO.class);
		ValidatorUtility.isNotNull(ticket, ResponseCodeConstant.INVALID_TICKET_NUMBER);

		Long agentLevelDataId = getAgentLevelIdFromTicket(ticket);
		ValidatorUtility.isNotNull(agentLevelDataId, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		log.info("ticket id: {}, agentLevelDataId: {}", ticketId, agentLevelDataId);
		AgentLevelDataDTO agentLevelData = agentLevelDataRepo.findByAgentLevelId(agentLevelDataId);
		ValidatorUtility.isNotNull(agentLevelData, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, agentLevelData);
	}

	private Long getAgentLevelIdFromTicket(TicketDTO ticket) {
		try {
			return Long.valueOf(ticket.getAgentLevelDataId());
		} catch (Exception e) {
			log.info("exception in getAgentLevelIdFromTicket: {}", e.getMessage());
			return null;
		}
	}

}
