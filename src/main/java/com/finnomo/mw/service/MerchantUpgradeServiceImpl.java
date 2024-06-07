package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.MerchantUpgradeDto;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.NotificationType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class MerchantUpgradeServiceImpl implements MerchantUpgradeService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Autowired
	private CustomerKycRepository customerKycRepository;

	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;

	@Autowired
	private AgentAccessRightsRepo agentAccessRightsRepository;

	@Autowired
	private AgentLevelDataRepository agentLevelDataRepository;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private Producer producer;

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Value("${brand.name}")
	private String brandName;

	@Override
	public ResponseDTO upgradeMerchant(HttpServletRequest request, MerchantUpgradeDto merchantUpgradeDto) {
		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel))
			merchantUpgradeDto.setCustomerId(Utility.getCustomerId(request));
		log.info("upgradeMerchant request, with customerId: {}", merchantUpgradeDto.getCustomerId());
		Long customerId = merchantUpgradeDto.getCustomerId();
		ValidatorUtility.isNotNull(customerId, ResponseCodeConstant.INVALID_REQUEST_CODE);

		CustomerProfile profile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(customerId,
				UserType.ORGANIZATION, UserSubType.SMALL_SHOP_MERCHANT);
		ValidatorUtility.isNotNull(profile, ResponseCodeConstant.PROFILE_DOES_NOT_EXIST_CODE);
		log.info("profile exists cusomerId: {}", customerId);

		if (Boolean.FALSE.equals(profile.getIsEnabled())) {
			log.info("profile is inactive");
			throw new ValidationException(ResponseCodeConstant.INACTIVE_ACCOUNT);
		}
		log.info("profile active cusomerId: {}", customerId);
		merchantUpgradeDto.setCustomerProfile(profile);

		OrganizationDetails organizationDetails = organizationDetailsRepository.findByOrgId(customerId);
		ValidatorUtility.isNotNull(organizationDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);
		merchantUpgradeDto.setOrganizationDetails(organizationDetails);
		log.info("organizationDetails exists customerId: {}", customerId);

		UserDetail userDetail = userDetailRepository.findFirstByCustomerId(customerId);
		ValidatorUtility.isNotNull(userDetail, ResponseCodeConstant.NO_DATA_FOUND_CODE);
		merchantUpgradeDto.setUserDetail(userDetail);
		log.info("userDetail exists customerId: {}", customerId);

		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdAndKycStatusOrderByCreationDateTimeDesc(customerId, KycStatus.SUCCESS);
		ValidatorUtility.isNotNull(customerKyc, ResponseCodeConstant.KYC_NOT_APPROVED);
		log.info("kyc approved cusomerId: {}", customerId);

		BORequestType requestType = BORequestType.MERCHANT_UPGRADE;
		log.info("checking for pending ticket");
		SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder().categoryType(requestType.name())
				.ticketStatus(ApplicationConstants.PENDING_STATUS).customerId(customerId).build();
		List<TicketDetailsModel> tickets = ticketDetailsRepository.searchTickets(searchTicketDto);
		if (!CollectionUtils.isEmpty(tickets)) {
			log.info("Pending ticket already found in system with ticketId: {}", tickets.get(0).getTicketId());
			throw new ValidationException(ResponseCodeConstant.TICKET_ALREADY_PRESENT,
					new Object[] { requestType, tickets.get(0).getTicketId() });
		}

		log.info("creating ticket as per agent");
		merchantUpgradeDto.setRequestType(requestType);

		SaveCistDTO cistDTO = createTicket(request, merchantUpgradeDto, profile);
		log.info("ticket created");
		SaveTicketResponse saveTicketResponse = ticketDetailsRepository.saveTicket(cistDTO);
		log.info("ticket Saved: {}", saveTicketResponse);

		if (Boolean.TRUE.equals(merchantUpgradeDto.getIsAutoApproved())) {
			log.info("ticket is autoapproved, So performing action");
			return performAction(merchantUpgradeDto);
		}
		
		return responseDTOBuilder.build(ResponseCodeConstant.MERCHANT_UPGRADE_SUCCESS, saveTicketResponse,
				new Object[] { String.valueOf(saveTicketResponse.getTicketId()) });
	}

	private SaveCistDTO createTicket(HttpServletRequest request, MerchantUpgradeDto merchantUpgradeDto,
			CustomerProfile customerProfile) {
//		create ticket from APP and WEB
		SaveCistDTO cistDTO = new SaveCistDTO();
		String module = "view_approve_merchant_functionality";

		cistDTO.setCustomerId(String.valueOf(merchantUpgradeDto.getCustomerId()));
		cistDTO.setRequesterUserType("CUST");
		cistDTO.setTicketCategory(merchantUpgradeDto.getRequestType().name());
		cistDTO.setRequestSubject("Organization Account");
		cistDTO.setRequestDescription("creating Organization update ticket");
		cistDTO.setNationality(customerProfile.getCustomerNationality());
		cistDTO.setTicketData(Utility.createTicketData(merchantUpgradeDto));

		if (Channel.WEB.equals(Utility.getChannel(request))) {
			AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(merchantUpgradeDto.getRequestType())
					.customerId(merchantUpgradeDto.getCustomerId())
					.recordId(String.valueOf(customerProfile.getCustomerProfileId())).build();
			log.info("updating Ticket as per Agent Role");
			updateTicketAsPerAgent(request, merchantUpgradeDto, cistDTO, agentLevelData, module);
			agentLevelData = agentLevelDataRepository.save(agentLevelData);
			cistDTO.setAgentLevelDataId(Utility.valueOf(agentLevelData.getAgentLevelId()));
		}

		return cistDTO;
	}

	private void updateTicketAsPerAgent(HttpServletRequest request, MerchantUpgradeDto merchantUpgradeDto,
			SaveCistDTO cistDTO, AgentLevelDataDTO agentLevelData, String module) {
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
			merchantUpgradeDto.setIsAutoApproved(Boolean.TRUE);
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
			merchantUpgradeDto.setIsAutoApproved(Boolean.FALSE);
			agentLevelData.setL1AgentId(String.valueOf(agentId));
			agentLevelData.setL1AgentName(agentDetail.getAgentName());
			agentLevelData.setL1ApproveComment(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveReason(ApplicationConstants.AUTO_APPROVED);
			agentLevelData.setL1ApproveStatus(ApplicationConstants.APPROVED_STATUS);
			agentLevelData.setL1ApproveDateTime(new Timestamp(System.currentTimeMillis()));
		}
	}

	private ResponseDTO performAction(MerchantUpgradeDto merchantUpgradeDto) {

		CustomerProfile customerProfile = merchantUpgradeDto.getCustomerProfile();
		log.info("saving details after changing subType");
		webClient.saveCore(CoreAPIConstants.MERCHANT_UPGRADE, merchantUpgradeDto);
		log.info("saved details after changing subType");

		Map<String, Object> map = new HashMap<>();
		map.put(EngagementConstants.BRAND_NAME, brandName);
		map.put(EngagementConstants.MODULE, "Upgrade Merchant");
		map.put(EngagementConstants.MOBILE, customerProfile.getMobile());
		map.put(EngagementConstants.FIRST_NAME, customerProfile.getFirstName());
		QueueDTO queueDTO = QueueDTO.builder().codeConstant(EngagementConstants.UPGRADE_MERCHANT)
				.lang(customerProfile.getAppLanguage()).additionalFields(map).build();
		
		AgentDetail agentDetail = getAgentDetail(merchantUpgradeDto.getOrganizationDetails());
		if (agentDetail != null) {
			log.info("admin agent found for customerId: {}", customerProfile.getCustomerId());
			queueDTO.setAgentId(agentDetail.getAgentDetailId());
			producer.sendEmailAndSmsToTopic(queueDTO);
//			sending inapp noti
			queueDTO.setActionType(ClickAction.UPGRADE_MERCHANT.name());
			queueDTO.setNotificationType(NotificationType.INAPP.name());
			queueDTO.setNotificationChannel(NotificationChannels.INAPP);
			producer.sendMsgToTopic(queueDTO);
		}
		
		queueDTO.setAgentId(null);
		queueDTO.setCustomerId(customerProfile.getCustomerId());
		producer.sendEmailAndSmsToTopic(queueDTO);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}
	private AgentDetail getAgentDetail(OrganizationDetails orgDetails) {
		AgentDetail agentDetail = null;
		if (orgDetails != null) {
			agentDetail = agentDetailRepository.findFirstByCustomerIdAndMobile(orgDetails.getOrgId(),
					orgDetails.getAgentMobileNumber());

		}
		if (agentDetail == null) {
			agentDetail = agentDetailRepository.findAdminAgent(orgDetails.getOrgId());

		}
		return agentDetail;

	}

}
