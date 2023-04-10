package com.finnomo.mw.service;

import static com.finnomo.mw.repo.CustomerKycRepository.IS_ENABLED;
import static com.finnomo.mw.repo.CustomerKycRepository.KYC_STATUS;
import static com.finnomo.mw.repo.CustomerKycRepository.KYC_TICKET_ID;
import static com.finnomo.mw.repo.CustomerKycRepository.TICKET_TYPE;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.IdDetail;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.UpdateKycDataDto;
import com.finnomo.mw.dto.UpdateKycDto;
import com.finnomo.mw.dto.UpdateKycMasterDto;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.idtype.IdFactory;
import com.finnomo.mw.idtype.IdType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerOperationLogging.OperationStatus;
import com.finnomo.mw.model.CustomerOperationLogging.OperationType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.DateUtility;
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
public class KycServiceImpl implements KycService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private CustomerKycRepository customerKycRepository;
	@Autowired
	private CustomerOperationService customerOperationService;
	@Autowired
	private IdFactory idFactory;
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	private Producer producer;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private AgentDetailRepository agentDetailRepository;
	@Autowired
	private AgentTypeFactory agentTypeFactory;
	@Autowired
	private EventLockService eventLockService;
	@Autowired
	private TicketService ticketService;

	@Value("${brand.name}")
	private String brandName;

	@Override
	public ResponseDTO updateKyc(HttpServletRequest request, UpdateKycDto updateKycDto) {
		UpdateKycMasterDto masterDto = UpdateKycMasterDto.builder().build();
		updateKycDto.setKycTicketType(
				StringUtils.defaultIfBlank(updateKycDto.getKycTicketType(), ApplicationConstants.RESUBMIT_KYC));
		if (updateKycDto.getKycId() != null && updateKycDto.getKycStatusType() != null) {
			log.info("request is for updateKycData with kycId: {} status: {}", updateKycDto.getKycId(),
					updateKycDto.getKycStatusType());
			return updateKycData(request, getUpdateKycDataDto(updateKycDto));
		}
		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel))
			updateKycDto.setCustomerId(Utility.getCustomerId(request));
		validateUpdateKycRequest(request, updateKycDto, masterDto);
		log.info("Resubmit Request validations passed");

		updateKycDto.setTicketId(
				ObjectUtils.defaultIfNull(updateKycDto.getTicketId(), masterDto.getCustomerProfile().getCustomerId()));
		AgentType agentType = null;
		if (Channel.WEB.equals(channel))
			agentType = maintainAgentLevelData(request, updateKycDto);

		Map<String, Object> kycUpdates = new HashMap<>();
		Map<String, Object> profileUpdates = new HashMap<>();
		ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.PENDING_CODE);
		if (Channel.APP.equals(channel) || (agentType != null && agentType.isRequestCompleted(updateKycDto))) {
			updateKycByCase(request, updateKycDto, masterDto, profileUpdates, kycUpdates);
			log.info("Resubmit Request updated");

			responseDTO = sendNotification(request, updateKycDto, masterDto);
			log.info("notification send to Kafka");

			if (responseDTO.getStatusCode() >= ResponseCodeConstant.SUCCESS_CODE)
				customerOperationService.saveUpdateCustomerOperations(request, masterDto.getCustomerProfile(),
						OperationStatus.SUCCESS, updateKycDto.getOperationType());
		}
		return responseDTO;
	}

	private void validateUpdateKycRequest(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {

		validateCustomerProfile(request, updateKycDto.getCustomerId(), updateKycDto.getUserType(), masterDto);
		validateCustomerKyc(request, updateKycDto, masterDto);
		validateResidentIdType(updateKycDto);
		validateAsPerOperationType(request, updateKycDto, masterDto);
	}

	private void validateCustomerProfile(HttpServletRequest request, Long customerId, UserType userType,
			UpdateKycMasterDto masterDto) {

		CustomerProfile profile = customerProfileRepository.findByCustomerIdAndUserType(customerId, userType);
		if (profile == null || Boolean.FALSE.equals(profile.getIsEnabled())) {
			log.info("validateCustomerProfile(), fails for customerId: {}", customerId);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		masterDto.setCustomerProfile(profile);

	}

	private void validateCustomerKyc(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {
		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdOrderByCreationDateTimeDesc(updateKycDto.getCustomerId());
		if (customerKyc == null) {
			log.info("No Kyc found for customerId: {}", updateKycDto.getCustomerId());
			customerOperationService.saveUpdateCustomerOperations(request, masterDto.getCustomerProfile(),
					OperationStatus.FAILURE, OperationType.KYC_UPDATE);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		masterDto.setCustomerKyc(customerKyc);
	}

	private void validateResidentIdType(UpdateKycDto updateKycDto) {
		IdType idType = idFactory.getInstance(updateKycDto.getResidentIdType());
		if (idType == null) {
			log.info("No implementation found for IdType: {}", updateKycDto.getResidentIdType());
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		updateKycDto.setIdType(idType);
		IdDetail idDetail = IdDetail.builder().idNumber(updateKycDto.getResidentId())
				.idExpiry(updateKycDto.getResidentIdExpiryDate()).idType(updateKycDto.getResidentIdType())
				.visaNumber(updateKycDto.getVisaNo()).visaExpiry(updateKycDto.getVisaExpiryDate()).build();
		updateKycDto.setIdDetail(idDetail);
	}

	private void validateAsPerOperationType(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {
		if (OperationType.REJECTED_KYC_RESUBMIT.equals(updateKycDto.getOperationType()))
			validateReSubmitKyc(request, updateKycDto, masterDto);
		else if (OperationType.KYC_UPDATE.equals(updateKycDto.getOperationType()))
			validateKycUpdate(updateKycDto, masterDto);
		else
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
	}

	private void validateReSubmitKyc(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {

		if (!updateKycDto.getResidentId().equalsIgnoreCase(masterDto.getCustomerProfile().getResidentId())) {
			log.info("Invalid RID Code: {}", updateKycDto.getResidentId());
			throw new ValidationException(ResponseCodeConstant.INVALID_RID_CODE,
					new Object[] { updateKycDto.getResidentIdType(), updateKycDto.getResidentId() });
		}

		if (Boolean.TRUE.equals(masterDto.getCustomerKyc().getIsEnabled())) {
			log.info("Kyc not rejected yet for customerId: {}", updateKycDto.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.KYC_NOT_REJECTED_CODE);
		}

		updateKycDto.getIdType().validateSignature(updateKycDto.getIdDetail());
		Long ticket = getResubmitTicket(request, updateKycDto, masterDto);
		updateKycDto.setTicketId(ticket);

	}

	private Long getResubmitTicket(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {
		SaveCistDTO saveCistDTO = ticketService.createTicketRequest(null, updateKycDto.getCustomerId(),
				ApplicationConstants.RESUBMIT_KYC, "RESUBMIT KYC", "RESUBMIT KYC VIA ", masterDto.getCustomerProfile(),
				request.getRequestURI());
		ResponseDTO responseDTO = ticketService.callTicketingSystem(null, updateKycDto.getCustomerId(),
				request.getRequestURI(), saveCistDTO);

		if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE) {
			SaveTicketResponse saveTicketResponse = webClient.getFirstInstance(responseDTO, SaveTicketResponse.class);
			return saveTicketResponse.getTicketId();
		}
		return null;
	}

	private void validateKycUpdate(UpdateKycDto updateKycDto, UpdateKycMasterDto masterDto) {

		if (!KycStatus.SUCCESS.equals(masterDto.getCustomerKyc().getKycStatus())) {
			log.info("kyc status is not Success for validateKycUpdate()");
			throw new ValidationException(ResponseCodeConstant.KYC_NOT_APPROVED);
		}

		if (!masterDto.getCustomerProfile().getResidentId().equalsIgnoreCase(updateKycDto.getResidentId())
				&& !updateKycDto.getDob()
						.equals(DateUtility.getLongFromSQLDate(masterDto.getCustomerProfile().getDateOfBirth()))) {
			log.info("rid Mismatch");
			throw new ValidationException(ResponseCodeConstant.RID_MISMATCH,
					new Object[] { masterDto.getCustomerProfile().getResidentIdType(),
							masterDto.getCustomerProfile().getMobile(), updateKycDto.getResidentId() });
		}

		updateKycDto.getIdType().validateSignature(updateKycDto.getIdDetail());
	}

	private void updateKycByCase(HttpServletRequest request, UpdateKycDto updateKycDto, UpdateKycMasterDto masterDto,
			Map<String, Object> profileUpdates, Map<String, Object> kycUpdates) {
		CustomerKyc kycInstance = masterDto.getCustomerKyc();
		CustomerProfile profileInstance = masterDto.getCustomerProfile();
		String kycTicketId = updateKycDto.getTicketId() == null ? null : String.valueOf(updateKycDto.getTicketId());
		if (OperationType.REJECTED_KYC_RESUBMIT.equals(updateKycDto.getOperationType())) {
			CustomerKyc kycModel = CustomerKyc.builder().customerId(kycInstance.getCustomerId()).isEnabled(true)
					.kycStatus(KycStatus.PENDING).kycType(kycInstance.getKycType())
					.creationDateTime(new Timestamp(System.currentTimeMillis()))
					.referanceId(kycInstance.getReferanceId()).kycTicketId(kycTicketId)
					.ticketType(updateKycDto.getKycTicketType()).residentId(updateKycDto.getResidentId())
					.ridExpiryDate(new Date(updateKycDto.getResidentIdExpiryDate())).build();

			kycInstance = webClient.saveCore(CoreAPIConstants.CUSTOMER_KYC, kycModel, CustomerKyc.class);
		} else if (OperationType.KYC_UPDATE.equals(updateKycDto.getOperationType())) {

			kycUpdates.put(KYC_TICKET_ID, kycTicketId);
			kycUpdates.put(TICKET_TYPE, updateKycDto.getKycTicketType());
			kycUpdates.put(IS_ENABLED, true);

			updateKycDto.getIdType().unlockEvents(updateKycDto.getCustomerId());
		}
		updateKycDto.getIdType().getUpdates(profileUpdates, updateKycDto.getIdDetail());

		if (!profileUpdates.isEmpty()) {
			profileInstance = webClient.updateCore(
					CoreAPIConstants.CUSTOMER_PROFILE + profileInstance.getCustomerProfileId(), profileUpdates,
					CustomerProfile.class);
		}

		if (!kycUpdates.isEmpty()) {
			kycInstance = webClient.updateCore(CoreAPIConstants.CUSTOMER_KYC + kycInstance.getKycDetailsId(),
					kycUpdates, CustomerKyc.class);
		}

		masterDto.setCustomerProfile(profileInstance);
		masterDto.setCustomerKyc(kycInstance);

	}

	private ResponseDTO sendNotification(HttpServletRequest request, UpdateKycDto updateKycDto,
			UpdateKycMasterDto masterDto) {
		ResponseDTO responseDTO = null;
		QueueDTO queueDTO = QueueDTO.builder().customerId(updateKycDto.getCustomerId())
				.lang(masterDto.getCustomerProfile().getAppLanguage()).notificationChannel(NotificationChannels.MESSAGE)
				.build();
		Channel channel = Utility.getChannel(request);
		if (Channel.APP.equals(channel)
				&& OperationType.REJECTED_KYC_RESUBMIT.equals(updateKycDto.getOperationType())) {
			queueDTO.setCodeConstant(EngagementConstants.RJECTED_KYC_RESUBMIT_SUCCESS_SMS);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.RJECTED_KYC_RESUBMIT_SUCCESS_CODE,
					masterDto.getCustomerKyc(), new Object[] { updateKycDto.getTicketId() });
		} else if (channel.equals(Channel.WEB) && (updateKycDto.getOperationType() != null
				&& updateKycDto.getOperationType().equals(OperationType.KYC_EXTEND))) {
			queueDTO.setCodeConstant(EngagementConstants.KYC_EXTENSION_SUCCESS_SMS);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.KYC_EXTENSION_SUCCESS_CODE,
					masterDto.getCustomerKyc(), new Object[] { brandName });
		} else {
			queueDTO.setCodeConstant(EngagementConstants.KYC_RESUBMIT_SUCCESS_SMS);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.RESUBMIT_SUCCESS_CODE,
					masterDto.getCustomerKyc(),
					new Object[] { masterDto.getCustomerProfile().getResidentIdType(), brandName });
		}
		producer.sendEmailAndSmsToTopic(queueDTO);

		return responseDTO;
	}

	private UpdateKycDataDto getUpdateKycDataDto(UpdateKycDto updateKycDto) {
		UpdateKycDataDto updateKycDataDto = new UpdateKycDataDto();
		BeanUtils.copyProperties(updateKycDto, updateKycDataDto);
		return updateKycDataDto;
	}

	private ResponseDTO updateKycData(HttpServletRequest request, UpdateKycDataDto updateKycDataDto) {
		updateKycDataDto.setTicketId(updateKycDataDto.getKycId());

		UpdateKycMasterDto masterDto = validateUpdateKycDataRequest(request, updateKycDataDto);

		AgentType agentType = maintainAgentLevelData(request, updateKycDataDto);

		if (agentType.isRequestCompleted(updateKycDataDto)) {
			Map<String, Object> kycUpdates = new HashMap<>();
			kycUpdates.put(KYC_STATUS, updateKycDataDto.getKycStatusType());
			kycUpdates.put(IS_ENABLED, KycStatus.SUCCESS.equals(updateKycDataDto.getKycStatusType()));

			QueueDTO queueDTO = QueueDTO.builder().customerId(updateKycDataDto.getCustomerId())
					.lang(masterDto.getCustomerProfile().getAppLanguage()).build();
			Map<String, Object> additionalFields = new HashMap<>();
			if (KycStatus.SUCCESS.equals(updateKycDataDto.getKycStatusType())) {

				queueDTO.setCodeConstant(EngagementConstants.REGISTRATION_SUCCESS_CODE);
				additionalFields.put(EngagementConstants.KYC_TYPE, masterDto.getCustomerKyc().getKycType());

				eventLockService.unlockByEvent(updateKycDataDto.getCustomerId(), LockEventType.KYC_APPROVED);
				eventLockService.unlockByEvent(updateKycDataDto.getCustomerId(), LockEventType.QID_EXTENDED);
			} else {

				queueDTO.setCodeConstant(EngagementConstants.UPDATE_KYC_FAILURE_CODE);
				additionalFields.put(EngagementConstants.BRAND_NAME, brandName);
				additionalFields.put(EngagementConstants.REJECTION_REASON, updateKycDataDto.getApproveReason());

				eventLockService.lockByEvent(null, updateKycDataDto.getCustomerId(), LockEventType.KYC_REJECTED);
			}
			queueDTO.setAdditionalFields(additionalFields);

			producer.sendEmailAndSmsToTopic(queueDTO);
			customerKycRepository.update(masterDto.getCustomerKyc(), kycUpdates);
		}

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private AgentType maintainAgentLevelData(HttpServletRequest request, AgentActionDto agentActionDto) {
		Long agentId = Utility.getAgentId(request);
		log.info("agentId: {}", agentId);
		ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_REQUEST_CODE);

		AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
		ValidatorUtility.isNotNull(agentDetail, ResponseCodeConstant.INVALID_REQUEST_CODE);

		agentActionDto.setAgentId(agentId);
		agentActionDto.setAgentDetail(agentDetail);

		AgentType agentType = agentTypeFactory.getInstance(agentDetail.getAgentLevel());
		ValidatorUtility.isNotNull(agentType, ResponseCodeConstant.INVALID_REQUEST_CODE);

//		maker checker flow
		AgentLevelDataDTO agentLevelData = agentType.validateAgentLevelData(agentActionDto);
		agentType.updateAgentLevelData(agentActionDto, agentLevelData);
		return agentType;
	}

	private UpdateKycMasterDto validateUpdateKycDataRequest(HttpServletRequest request,
			UpdateKycDataDto updateKycDataDto) {

		Channel channel = Utility.getChannel(request);
		if (!Channel.WEB.equals(channel)) {
			log.info("Only WEB is Allowed here ");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		UpdateKycMasterDto masterDto = new UpdateKycMasterDto();
		Long customerId = updateKycDataDto.getCustomerId();
		validateCustomerProfile(request, customerId, updateKycDataDto.getUserType(), masterDto);
		CustomerKyc customerKyc = customerKycRepository.findFirstByCustomerIdOrderByCreationDateTimeDesc(customerId);
		ValidatorUtility.isNotNull(customerKyc, ResponseCodeConstant.NO_DATA_FOUND_CODE);
		if (customerKyc.getIsEnabled() == null || Boolean.FALSE.equals(customerKyc.getIsEnabled())) {
			log.info("customerKyc not enabled");
			throw new ValidationException(ResponseCodeConstant.FAILURE_CODE);
		}

		if (!KycStatus.PENDING.equals(customerKyc.getKycStatus())) {
			log.info("Kyc status is not Pending: {}", customerKyc.getKycStatus());
			throw new ValidationException(ResponseCodeConstant.KYC_ALREADY_APPROVED_CODE);
		}
		masterDto.setCustomerKyc(customerKyc);

		return masterDto;
	}

}
