package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.UpdateCistDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.ProfileCreatorType;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.LivelinessSlab;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.LivelinessSlabRepository;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RegistrationTicketService {

	private static final ExecutorService threadpool = Executors.newFixedThreadPool(1);

	@Autowired
	LivelinessSlabRepository livelinessSlabRepository;
	@Autowired
	CustomerKycRepository customerKycRepository;
	@Autowired
	protected WebClientUtility webClient;
	@Autowired
	private CustomerAmlTicketServiceImpl customerAmlTicketServiceImpl;
	@Autowired
	private OrganizationAmlTicketServiceImpl organizationAmlTicketServiceImpl;

	public String createRegistrationTicket(Long requestId, Channel channel, CustomerProfile profile) {
		final Long custId = profile.getCustomerId();
		String ticket = null;
		try {
			log.info("RequestId: {} , Preparing TICKET API :{}", requestId, channel);
			ticket = createTicket(requestId, channel, profile);
			log.info("RequestId: {} ,Customer ID: {}, TICKET :{}", requestId, custId, ticket);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Error while generating ticket:{}", APIConstants.SIGNUP,
					requestId, custId, e.getMessage());
		}
		try {
			CustomerKyc kycInstance = customerKycRepository
					.findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(profile.getCustomerId(), true);
			String ticketCategory = null;
			if (kycInstance != null) {
				log.info("ticket-{}, user type-{}", ticket, profile.getUserType());
				kycInstance.setKycTicketId(ticket);
				if (UserType.ORGANIZATION.equals(profile.getUserType())) {
					ticketCategory = "ORG KYC";
				} else {
					if (Channel.WEB.equals(channel))
						ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION_BO;
					else
						ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION;
				}
				kycInstance.setTicketType(ticketCategory);
				if (Boolean.TRUE.equals(profile.getIsAutoApproved()))
					kycInstance.setKycStatus(KycStatus.SUCCESS);
				log.info("Final kyc before saving : {}", kycInstance);
				webClient.saveCore(CoreAPIConstants.CUSTOMER_KYC, kycInstance);
			}
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error in ticket id Creation after aml check:{}",
					APIConstants.SIGNUP, profile.getCustomerId());
		}
		return ticket;
	}

	public String getSlabFromLivelinessSlab(LivelinessSlab.ModuleName moduleName,
			LivelinessSlab.FeatureName featureName, Double score) {
		List<LivelinessSlab> livelinessSlabs;
		String slabFound = null;
		try {
			livelinessSlabs = livelinessSlabRepository.findByModuleName(moduleName);
			log.info("livelinessSlabs size:{}", livelinessSlabs.size());
			if (!livelinessSlabs.isEmpty()) {
				for (LivelinessSlab slab : livelinessSlabs) {
					if (slab.getSlabStart() <= score && slab.getSlabEnd() >= score
							&& featureName.equals(slab.getFeatureName())) {
						slabFound = slab.getSlab().toString();
					}
				}
			}
			log.info("slabFound:{}, Value:{}, featureName:{}, moduleName:{}", slabFound, score, featureName,
					moduleName);
			return slabFound;
		} catch (Exception e) {
			log.error("Error in getSlabFromLivelinessSlab:{}", e.getMessage());
			return null;
		}
	}

	public String createTicket(Long requestId, Channel channel, CustomerProfile profile) {

		String ticketId = null;
		Long customerId = profile.getCustomerId();
		try {
			log.info("RequestId: {} , Preparing TICKET API :{}", requestId, channel);

			String requestSubject = "saving user";
			String requestDescription = "creating registration ticket";

			String ticketCategory = "";
			if (UserType.ORGANIZATION.equals(profile.getUserType())) {
				ticketCategory = "ORG KYC";
				requestSubject = "ORGANIZATIONKYC";
			} else {
				if (Channel.WEB.equals(channel))
					ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION_BO;
				else
					ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION;
			}

			SaveCistDTO saveCistDto;
			if (profile.getUserType().equals(UserType.CUSTOMER)) {
				saveCistDto = customerAmlTicketServiceImpl.createTicketRequest(profile, ticketCategory, requestSubject,
						requestDescription);
			} else {
				saveCistDto = organizationAmlTicketServiceImpl.createTicketRequest(profile, ticketCategory,
						requestSubject, requestDescription);
			}

			log.info("API:{}, requestId:{}, createTicket dto : {}", APIConstants.SIGNUP, requestId, saveCistDto);
			ResponseDTO responseDTO = webClient.saveTicket(CoreAPIConstants.SAVE_TICKET, saveCistDto);

			if (ResponseCodeConstant.SUCCESS_CODE == responseDTO.getStatusCode()) {
				log.info("API:{}, requestId:{}, ticket  generated for this user : {}, data:{}", APIConstants.SIGNUP,
						requestId, customerId, responseDTO);

				SaveTicketResponse saveTicketResponseBody = webClient.getFirstInstance(responseDTO,
						SaveTicketResponse.class);
				log.info("API:{}, requestIDl{},  saveticketBody:{}", APIConstants.SIGNUP, requestId,
						saveTicketResponseBody);

				ticketId = String.valueOf(saveTicketResponseBody.getTicketId());
				log.info("RequestId:{} , Ticket Generated : {} ", requestId, ticketId);
				if ((Channel.APP.equals(channel) || Channel.CRON.equals(channel))
						&& Boolean.TRUE.equals(profile.getIsAutoApproved())) {
					AgentLevelDataDTO agentLevelData = createSystemApprovedL1Data(profile, BORequestType.UPDATE_KYC);
					log.info("agent Level Data:{}", agentLevelData);
					UpdateCistDTO updateCistDTO = getUpdateTicketRequest(saveTicketResponseBody.getTicketId(), "L2",
							TicketStatus.APPROVED.name(), TicketStatus.APPROVED.name(),
							profile.getCustomerNationality(), saveTicketResponseBody.getTechUserId(),
							APIConstants.SIGNUP);

					agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveStatus(ApplicationConstants.Status.APPROVED);
					agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
					webClient.saveCore(CoreAPIConstants.SAVE_AGENT_DATA, agentLevelData);
					log.info("agentLevelData :{}", agentLevelData);
					responseDTO = webClient.updateTicket(CoreAPIConstants.UPDATE_TICKET, updateCistDTO);
					log.info("Ticket  closed for this user  : {}, data:{}", profile.getCustomerId(), responseDTO);
				}

				if (profile.getCreatedBy() != null
						&& Boolean.TRUE.equals(profile.getCreatedBy().equals(ProfileCreatorType.STORE_AGENT.name())
								|| profile.getCreatedBy().equals(ProfileCreatorType.STORE_MANAGER.name()))) {
					AgentLevelDataDTO agentLevelData = createSystemApprovedL1Data(profile, BORequestType.UPDATE_KYC);
					log.info("agent Level Data:{}", agentLevelData);
					UpdateCistDTO updateCistDTO = getUpdateTicketRequest(saveTicketResponseBody.getTicketId(), "L2",
							TicketStatus.APPROVED.name(), TicketStatus.APPROVED.name(),
							profile.getCustomerNationality(), saveTicketResponseBody.getTechUserId(),
							APIConstants.SIGNUP);

					agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveStatus(ApplicationConstants.Status.APPROVED);
					agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
					webClient.saveCore(CoreAPIConstants.SAVE_AGENT_DATA, agentLevelData);
					log.info("agentLevelData:{}", agentLevelData);
					responseDTO = webClient.updateTicket(CoreAPIConstants.UPDATE_TICKET, updateCistDTO);
					log.info("Ticket  closed for this user : {}, data:{}", profile.getCustomerId(), responseDTO);
				}

				if (profile.getUserType().equals(UserType.STORE)) {
					AgentLevelDataDTO agentLevelData = createAutoApprovedL1Data(profile,
							BORequestType.STORE_REGISTRATION);
					log.info("agentLevelData:{}", agentLevelData);
					UpdateCistDTO updateCistDTO = getUpdateTicketRequest(saveTicketResponseBody.getTicketId(), "L2",
							TicketStatus.APPROVED.name(), TicketStatus.APPROVED.name(),
							profile.getCustomerNationality(), saveTicketResponseBody.getTechUserId(),
							APIConstants.SIGNUP);
					responseDTO = webClient.updateTicket(CoreAPIConstants.UPDATE_TICKET, updateCistDTO);
					log.info("Ticket  closed for this user : {}, data:{}", profile.getCustomerId(), responseDTO);
				}
				if (profile.getUserType().equals(UserType.CUSTOMER)) {
//					if (isTicketAutoApproved)
////						sendSuccessfulRegistrationNotification(requestId, ticketId, profile);
//					else
////						sendPendingRegistrationNotification(requestId, ticketId, profile);
				}
			}

			return ticketId;

		} catch (Exception e) {

			log.error("RequestId:{} , createTicket, Ticketing System did not run properly:{}", requestId,
					e.getMessage());
			return null;
		}

	}

	public AgentLevelDataDTO createSystemApprovedL1Data(CustomerProfile profile, BORequestType module) {

		CustomerKyc kyc1 = customerKycRepository
				.findFirstByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());

		log.info("createSystemApprovedL1Data: Customer Id:{} , RecordId : {} ", profile.getCustomerId(),
				kyc1.getKycDetailsId());

		AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(module)
				.customerId(profile.getCustomerId()).recordId(String.valueOf(kyc1.getKycDetailsId()))
				.creationDateTime(new Timestamp(System.currentTimeMillis()))
				.l1ApproveComment(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveReason(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveStatus(ApplicationConstants.APPROVED_STATUS)
				.l1ApproveDateTime(new Timestamp(System.currentTimeMillis())).build();
		webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, agentLevelData);

		return agentLevelData;
	}

	public AgentLevelDataDTO createAutoApprovedL1Data(CustomerProfile profile, BORequestType module) {

		AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(module)
				.customerId(profile.getCustomerId()).recordId(String.valueOf(profile.getCustomerProfileId()))
				.creationDateTime(new Timestamp(System.currentTimeMillis()))
				.l1ApproveComment(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveReason(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveStatus(ApplicationConstants.Status.APPROVED)
				.l1ApproveDateTime(new Timestamp(System.currentTimeMillis())).build();

		webClient.saveCore(CoreAPIConstants.SAVE_AGENT_DATA, agentLevelData);
		return agentLevelData;
	}

	public UpdateCistDTO getUpdateTicketRequest(Long ticketId, String requesterUserType, String l1Status,
			String l2Status, String nationality, String techUserId, String api) {

		try {
			log.info(ApplicationConstants.LOG_PREFIX + ",  getUpdateTicketRequest ticket request for requestId", api,
					null, null);

			return UpdateCistDTO.builder().ticketId(ticketId).requesterUserType(requesterUserType).l1Status(l1Status)
					.l2Status(l2Status).nationality(nationality).techUserId(techUserId).build();
		} catch (Exception e) {
			log.error(
					ApplicationConstants.LOG_PREFIX
							+ ",  There was some error getUpdateTicketRequest ticket request:{}",
					api, null, null, e.getMessage());

			return null;
		}

	}

}
