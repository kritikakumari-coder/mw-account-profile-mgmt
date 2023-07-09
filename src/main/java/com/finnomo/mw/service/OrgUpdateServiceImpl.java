package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class OrgUpdateServiceImpl implements OrgUpdateService {

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Autowired
	private BORequestServiceFactory boRequestServiceFactory;

	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private AgentAccessRightsRepo agentAccessRightsRepository;

	@Autowired
	private AgentLevelDataRepository agentLevelDataRepository;

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Override
	public ResponseDTO orgUpdate(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {
		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel))
			orgUpdateDto.setCustomerId(Utility.getCustomerId(request));

		log.info("customerId for orgUpdate: {}", orgUpdateDto.getCustomerId());
		BORequest boRequest = boRequestServiceFactory.getInstance(orgUpdateDto.getRequestType());

		boRequest.validateBoRequest(request, orgUpdateDto);
		log.info("boRequest validated, requestType: {}", orgUpdateDto.getRequestType());

		Long agentId = Utility.getAgentId(request);

		//for KYC document i.e; CR, dont update details without ticketing
		if (isSelfAgent(agentId, channel, orgUpdateDto.getCustomerId()) && StringUtils.isNotEmpty(orgUpdateDto.getOrgDetails().getCrNo()) && StringUtils.isNotEmpty(orgUpdateDto.getOrgDetails().getCrExpiry())) {
			//direct perfom action
			log.info("self agent, So direct update no ticket required");
			return boRequest.performAction(request, orgUpdateDto);
		} else {
			//ticket flow
			log.info("agentId: {}", agentId);
			if(Channel.WEB.equals(channel))
				ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_AGENT_ID);

			log.info("checking for pending ticket");
			SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
					.ticketCategory(orgUpdateDto.getRequestType().name()).categoryType("ALL")
					.ticketStatus(ApplicationConstants.PENDING_STATUS).customerId(orgUpdateDto.getCustomerId()).build();
			List<TicketDetailsModel> tickets = ticketDetailsRepository.searchTickets(searchTicketDto);
			if (!CollectionUtils.isEmpty(tickets)) {
				log.info("Pending ticket already found in system with ticketId: {}", tickets.get(0).getTicketId());
				throw new ValidationException(ResponseCodeConstant.TICKET_ALREADY_PRESENT,
						new Object[] { orgUpdateDto.getRequestType(), tickets.get(0).getTicketId() });
			}
			log.info("No pending ticket for {} for {}", orgUpdateDto.getCustomerId(), orgUpdateDto.getRequestType());

			log.info("creating ticket");
			SaveCistDTO cistDTO = createTicket(request, orgUpdateDto, orgUpdateDto.getCustomerProfile());
			SaveTicketResponse saveTicketResponse = ticketDetailsRepository.saveTicket(cistDTO);

			if (Boolean.TRUE.equals(orgUpdateDto.getIsAutoApproved())) {
				log.info("performing action due to autoapproved case");
				return boRequest.performAction(request, orgUpdateDto);
			}

			return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE, new Object[] { String.valueOf(saveTicketResponse.getTicketId()) });
		}
	}

	private boolean isSelfAgent(Long agentId, Channel channel, Long customerId) {
		if (Channel.APP.equals(channel))
			return true;
		List<AgentDetail> agentDetails = agentDetailRepository.findAllByCustomerId(customerId);
		return agentDetails.stream().anyMatch(x -> x.getAgentDetailId().equals(agentId));
	}

	private SaveCistDTO createTicket(HttpServletRequest request, OrgUpdateDto orgUpdateDto,
			CustomerProfile customerProfile) {
//		create ticket from APP and WEB
		SaveCistDTO cistDTO = new SaveCistDTO();
		String module = ApplicationConstants.ORG_UPDATE_BO_MODULE;

		cistDTO.setCustomerId(String.valueOf(orgUpdateDto.getCustomerId()));
		cistDTO.setRequesterUserType("CUST");
		cistDTO.setTicketCategory(orgUpdateDto.getRequestType().name());
		cistDTO.setRequestSubject("Organization Account");
		cistDTO.setRequestDescription("creating Organization update ticket");
		cistDTO.setNationality(customerProfile.getCustomerNationality());
		cistDTO.setTicketData(Utility.createTicketData(orgUpdateDto));

		if (Channel.WEB.equals(Utility.getChannel(request))) {
			AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(orgUpdateDto.getRequestType())
					.customerId(orgUpdateDto.getCustomerId())
					.recordId(String.valueOf(customerProfile.getCustomerProfileId())).build();
			log.info("updating Ticket as per Agent Role");
			updateTicketAsPerAgent(request, orgUpdateDto, cistDTO, agentLevelData, module);
			agentLevelData = agentLevelDataRepository.save(agentLevelData);
			cistDTO.setAgentLevelDataId(Utility.valueOf(agentLevelData.getAgentLevelId()));
		}

		return cistDTO;
	}

	protected void updateTicketAsPerAgent(HttpServletRequest request, OrgUpdateDto orgUpdateDto, SaveCistDTO cistDTO,
			AgentLevelDataDTO agentLevelData, String module) {
		Long agentId = Utility.getAgentId(request);
		ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_AGENT_ID);

		AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
		ValidatorUtility.isNotNull(agentDetail, ResponseCodeConstant.INVALID_AGENT_DETAILS);

		AgentAccessRights agentAccessRights = agentAccessRightsRepository
				.findByUserIdAndModuleIgnoreCase(String.valueOf(agentId), module);
		ValidatorUtility.isNotNull(agentAccessRights, ResponseCodeConstant.INVALID_AGENT_ACCESS_RIGHTS,
				new Object[] { agentId, module });

		if (ApplicationConstants.NO_MC.equalsIgnoreCase(agentAccessRights.getMakerChecker())) {
			cistDTO.setRequesterUserType(ApplicationConstants.L2_USER_TYPE);
			cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setL2Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setTicketStatus(ApplicationConstants.APPROVED_STATUS);
			orgUpdateDto.setIsAutoApproved(Boolean.TRUE);
			agentLevelData.setL1AgentId(String.valueOf(agentId));
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));

			agentLevelData.setL2AgentId(String.valueOf(agentId));
			agentLevelData.setL2AgentName(agentDetail.getAgentName());
			agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));

		} else {
			cistDTO.setRequesterUserType(ApplicationConstants.L1_USER_TYPE);
			cistDTO.setL1Status(ApplicationConstants.APPROVED_STATUS);
			cistDTO.setL2Status(ApplicationConstants.PENDING_STATUS);
			orgUpdateDto.setIsAutoApproved(Boolean.FALSE);
			agentLevelData.setL1AgentId(String.valueOf(agentId));
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		}

	}

	@Override
	public ResponseDTO orgUpdateAccountType(HttpServletRequest request, @Valid OrgUpdateDetailDto orgUpdateDetailDto) {

		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel))
			orgUpdateDetailDto.setCustomerId(Utility.getCustomerId(request));

		log.info("Update accountType request : {} for the user : {}", orgUpdateDetailDto,
				orgUpdateDetailDto.getCustomerId());
		ValidatorUtility.isNotNull(orgUpdateDetailDto.getCustomerId(), ResponseCodeConstant.INVALID_REQUEST_CODE);
		CustomerProfile profile = customerProfileRepository
				.findByCustomerIdAndUserType(orgUpdateDetailDto.getCustomerId(), UserType.ORGANIZATION);

		log.info("Validating profile data fetched : {} for the user : {}", profile, orgUpdateDetailDto.getCustomerId());
		ValidatorUtility.isNotNull(profile, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		Map<String, Object> profileMap = new HashMap<>();
		profileMap.put(CustomerProfileRepository.ACCOUNT_TYPE, orgUpdateDetailDto.getUpdateDetails().getAccountType());
		log.info("Profile data set to update AccountType {} ", profileMap);
		customerProfileRepository.update(profileMap, profile);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

}
