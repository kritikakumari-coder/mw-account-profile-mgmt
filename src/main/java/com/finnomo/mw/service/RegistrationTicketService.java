package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.LoggerConstants;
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
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserSubType;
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
	TicketService ticketService;
	@Autowired
	protected WebClientUtility webClient;

	public String createRegistrationTicket(Long requestId, Channel channel, CustomerProfile profile) {
		Future<String> ticketFutureTask = null;
		final Long custId = profile.getCustomerId();
		String slabForFaceMatch = null;
		String slabForLiveliness = null;
		String slabForOcrValue = null;
		String[] slab = new String[3];
		try {
			log.info("RequestId: {} , Preparing TICKET API :{}", requestId, channel);
			if (UserType.CUSTOMER.equals(profile.getUserType()) && UserSubType.SELF.equals(profile.getUserSubType())
					&& (Channel.APP.equals(channel) || Channel.CRON.equals(channel))
					&& null != profile.getFaceMatchScore() && null != profile.getLivelinessScore()
					&& null != profile.getOcrValue()) {

				slabForFaceMatch = getSlabFromLivelinessSlab(LivelinessSlab.ModuleName.REGISTRATION,
						LivelinessSlab.FeatureName.FACE_MATCH, profile.getFaceMatchScore());
				slabForLiveliness = getSlabFromLivelinessSlab(LivelinessSlab.ModuleName.REGISTRATION,
						LivelinessSlab.FeatureName.LIVELINESS, profile.getLivelinessScore());
				slabForOcrValue = getSlabFromLivelinessSlab(LivelinessSlab.ModuleName.REGISTRATION,
						LivelinessSlab.FeatureName.OCRVALUE, profile.getOcrValue());
				slab[0] = slabForFaceMatch;
				slab[1] = slabForLiveliness;
				slab[2] = slabForOcrValue;
				log.info(
						"RequestId: {} , Preparing TICKET API :{}, slabForFaceMatch:{}, salbForLiveliness:{}, slabForOcrValue:{}",
						requestId, channel, slabForFaceMatch, slabForLiveliness, slabForOcrValue);

			}

			ticketFutureTask = threadpool.submit(new Callable<String>() {
				@Override
				public String call() throws Exception {
					return createTicket(requestId, channel, profile, slab);
				}
			});

			log.info(ApplicationConstants.LOG_PREFIX + " executing a future task : {} ", APIConstants.USER_SIGNUP,
					requestId, custId, ticketFutureTask.getClass());

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Error while generating ticket:{}", APIConstants.USER_SIGNUP,
					requestId, custId, e.getMessage());
		}
		String ticket = null;
		try {
			ticket = extractTicketId(ticketFutureTask, requestId, System.currentTimeMillis());
			// TODO : remove isenabled
			CustomerKyc kycInstance = customerKycRepository
					.findFirstByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
			String ticketCategory = null;

			if (kycInstance != null) {// slab3 change kyc status
				Map<String, Object> map = new HashMap<>();
				map.put(CustomerKycRepository.KYC_TICKET_ID, ticket);
				if (UserType.ORGANIZATION.equals(profile.getUserType())) {
					ticketCategory = "ORG KYC";
				} else {
					if (Channel.WEB.equals(channel))
						ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION_BO;
					else
						ticketCategory = ResponseConstant.TICKET_CATEGORY_REGISTRATION;
				}
				map.put(CustomerKycRepository.TICKET_TYPE, ticketCategory);
				if (((Channel.APP.equals(channel) || Channel.CRON.equals(channel))
						&& ApplicationConstants.SLAB3.equals(slabForFaceMatch)
						&& ApplicationConstants.SLAB3.equals(slabForLiveliness)
						&& ApplicationConstants.SLAB3.equals(slabForOcrValue))
						|| (Boolean.TRUE.equals(profile.getIsAutoApproved()))) {
					kycInstance.setKycStatus(KycStatus.SUCCESS);
				}
				customerKycRepository.update(map, kycInstance);
			}

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error in ticket id Creation after aml check:{}",
					APIConstants.USER_SIGNUP, profile.getCustomerId());
		} finally {
			shutDownExecutor();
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

	public String createTicket(Long requestId, Channel channel, CustomerProfile profile, String[] slab) {

		String ticketId = null;
		Long customerId = profile.getCustomerId();
		String slabForFaceMatch = slab[0];
		String slabForLiveliness = slab[1];
		String slabForOCRValue = slab[2];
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

			SaveCistDTO saveCistDto = ticketService.createTicketRequest(requestId, customerId, ticketCategory,
					requestSubject, requestDescription, profile, APIConstants.USER_SIGNUP);

			log.info("API:{}, requestId:{}, createTicket dto : {}", APIConstants.USER_SIGNUP, requestId, saveCistDto);
			ResponseDTO responseDTO = ticketService.callTicketingSystem(requestId, customerId, APIConstants.USER_SIGNUP,
					saveCistDto);

			if (ResponseCodeConstant.SUCCESS_CODE == responseDTO.getStatusCode()) {
				log.info("API:{}, requestId:{}, ticket  generated for this user : {}, data:{}",
						APIConstants.USER_SIGNUP, requestId, customerId, responseDTO);

				SaveTicketResponse saveTicketResponseBody = (SaveTicketResponse) responseDTO.getData();
				log.info("API:{}, requestIDl{},  saveticketBody:{}", APIConstants.USER_SIGNUP, requestId,
						saveTicketResponseBody);

				ticketId = String.valueOf(saveTicketResponseBody.getTicketId());
				log.info("RequestId:{} , Ticket Generated : {} ", requestId, ticketId);
				boolean isTicketAutoApproved = false;
				if ((Channel.APP.equals(channel) || Channel.CRON.equals(channel))
						&& ApplicationConstants.SLAB3.equals(slabForFaceMatch)
						&& ApplicationConstants.SLAB3.equals(slabForLiveliness)
						&& ApplicationConstants.SLAB3.equals(slabForOCRValue)) {
					AgentLevelDataDTO agentLevelData = createSystemApprovedL1Data(profile, BORequestType.UPDATE_KYC);
					log.info("agent Level Data:{}", agentLevelData);
					UpdateCistDTO updateCistDTO = ticketService.getUpdateTicketRequest(
							saveTicketResponseBody.getTicketId(), "L2", TicketStatus.APPROVED.name(),
							TicketStatus.APPROVED.name(), profile.getCustomerNationality(),
							saveTicketResponseBody.getTechUser(), APIConstants.USER_SIGNUP);

					agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
					agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
					webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, agentLevelData);

					log.info(LoggerConstants.AGENT_LEVEL_DATA, agentLevelData);
					log.info(
							"RequestId: {} , channel :{}, slabForFaceMatch:{}, salbForLiveliness:{}, slabForOCRValue:{}",
							requestId, channel, slabForFaceMatch, slabForLiveliness, slabForOCRValue);

					responseDTO = ticketService.callTicketingSystem(requestId, profile.getCustomerId(),
							APIConstants.USER_SIGNUP, updateCistDTO);
					isTicketAutoApproved = true;
					log.info(LoggerConstants.TICKET_CLOSED, profile.getCustomerId(), responseDTO);
				}

				if (Boolean.TRUE.equals(profile.getIsAutoApproved())) {
					AgentLevelDataDTO agentLevelData = createSystemApprovedL1Data(profile, BORequestType.UPDATE_KYC);
					log.info("agent Level Data:{}", agentLevelData);
					UpdateCistDTO updateCistDTO = ticketService.getUpdateTicketRequest(
							saveTicketResponseBody.getTicketId(), "L2", TicketStatus.APPROVED.name(),
							TicketStatus.APPROVED.name(), profile.getCustomerNationality(),
							saveTicketResponseBody.getTechUser(), APIConstants.USER_SIGNUP);

					agentLevelData.setL2ApproveComment(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveReason(ApplicationConstants.AUTO_APPROVED);
					agentLevelData.setL2ApproveStatus(ApplicationConstants.APPROVED_STATUS);
					agentLevelData.setL2ApproveDateTime(new Timestamp(System.currentTimeMillis()));
					webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, agentLevelData);

					log.info(LoggerConstants.AGENT_LEVEL_DATA, agentLevelData);
					log.info(
							"RequestId: {} , channel :{}, slabForFaceMatch:{}, salbForLiveliness:{}, slabForOCRValue:{}",
							requestId, channel, slabForFaceMatch, slabForLiveliness, slabForOCRValue);

					responseDTO = ticketService.callTicketingSystem(requestId, profile.getCustomerId(),
							APIConstants.USER_SIGNUP, updateCistDTO);
					isTicketAutoApproved = true;
					log.info(LoggerConstants.TICKET_CLOSED, profile.getCustomerId(), responseDTO);
				}

				if (profile.getUserType().equals(UserType.STORE)) {
					AgentLevelDataDTO agentLevelData = ticketService.createAutoApprovedL1Data(profile,
							BORequestType.STORE_REGISTRATION);
					log.info(LoggerConstants.AGENT_LEVEL_DATA, agentLevelData);
					UpdateCistDTO updateCistDTO = ticketService.getUpdateTicketRequest(
							saveTicketResponseBody.getTicketId(), "L2", TicketStatus.APPROVED.name(),
							TicketStatus.APPROVED.name(), profile.getCustomerNationality(),
							saveTicketResponseBody.getTechUser(), APIConstants.USER_SIGNUP);
					responseDTO = ticketService.callTicketingSystem(requestId, profile.getCustomerId(),
							APIConstants.USER_SIGNUP, updateCistDTO);
					log.info(LoggerConstants.TICKET_CLOSED, profile.getCustomerId(), responseDTO);
				}
				if (profile.getUserType().equals(UserType.CUSTOMER)) {
//					if (isTicketAutoApproved)
					// TODO : send notification
//						sendSuccessfulRegistrationNotification(requestId, ticketId, profile);
//					else
					// TODO : send notification
//						sendPendingRegistrationNotification(requestId, ticketId, profile);
				}
			}

			return ticketId;

		} catch (Exception e) {

			log.error("RequestId:{} , createTicket, Ticketing System did not run properly:{}", requestId,
					e.getMessage());
			return null;
		}

	}

//
	private String extractTicketId(Future<String> futureTask, Long requestId, Long startTime) {

		String ticketId = null;
		try {
			log.info("{}", System.currentTimeMillis() - startTime);
			while (!futureTask.isDone() && System.currentTimeMillis() - startTime < 60000)
				/* log.info("{}",System.currentTimeMillis()-startTime) */;
			ticketId = futureTask.isDone() ? (String) futureTask.get() : null;

		} catch (Exception e) {
			log.error("RequestId:{} , Error while creating ticket : {} ", requestId, e);
			ticketId = null;
		}
		return ticketId;
	}

	private void shutDownExecutor() {
		try {
			if (threadpool.isShutdown())
				threadpool.shutdown();
		} catch (Exception e) {
			log.error("shutDownExecutor {}", e.getMessage());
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

}
