package com.finnomo.mw.service;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.enums.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.CompareDataResponseDto;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.IdDetail;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ImageResponseDTO;
import com.finnomo.mw.dto.MerchantCoreMasterData;
import com.finnomo.mw.dto.OldNewValueDto;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.OrgUpdateBankDto;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.OrgUpdateFunctionalityDto;
import com.finnomo.mw.dto.OrgUpdateRequestDto;
import com.finnomo.mw.dto.OrganisationServiceChargeDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.dto.SignatoryUpdateModel;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.ImageType;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.OrgWpsStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.AgentAccessRights;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrgCommission;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentAccessRightsRepo;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrgCommissionRepository;
import com.finnomo.mw.repo.OrganisationBankRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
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

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	private OrganisationBankRepository organisationBankRepository;

	@Autowired
	private OrgCommissionRepository orgCommissionRepository;

	@Autowired
	private ImageRepository imageRepository;

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private RolesAccessMappingRepository rolesAccessMappingRepository;

	@Autowired
	private AgentRepository agentRepository;
	
	@Autowired
	private CustomerKycRepository customerKycRepository;
	
	@Value("${max.cc.limit}")
	private Integer maxCCLimit;


	private static Set<String> signatoryIgnoreFields = new HashSet<>(Arrays.asList("idDetails", "currentAddress",
			"permanentAddress", "isRfiRequired", "rfiFields", "signatoryId", "signatoryImageIds", "authSignId", "dob"));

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
		// wps pdd changes
		if (BORequestType.ORGANIZATION_UPDATE.equals(orgUpdateDto.getRequestType())) {
			log.info("checking for duplicate and primary CC.");
			List<OrgCC> orgCCList;
			OrgUpdateDetailDto orgUpdateDetailDto = (OrgUpdateDetailDto) orgUpdateDto;
			OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
			if (updateDetails != null && !CollectionUtils.isEmpty(updateDetails.getCcList())) {
				orgCCList = updateDetails.getCcList();
				log.info("adding cc details. size : {}", updateDetails.getCcList().size());
				log.info("ccList : {}", orgCCList);
				log.info("checking for duplicate and primary cc.");
				Set<String> uniqueCcNos = new HashSet<>();
				Set<String> duplicateCcNos = orgCCList.stream()
						.map(OrgCC::getCcNo)
						.filter(ccNo -> !uniqueCcNos.add(ccNo))
						.collect(Collectors.toSet());
				if (!duplicateCcNos.isEmpty()) {
					log.info("duplicte cc no in request.");
					return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
				}
				Optional<OrgCC> primaryCC = orgCCList.stream()
						.filter(orgCC -> Boolean.TRUE.equals(orgCC.getIsPrimary()))
						.findFirst();
				if (!primaryCC.isPresent()) {
					log.info("no primary cc found.");
					return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
				}
				log.info("primary cc found.");
				orgCCList.forEach(cc -> {
					cc.setPrimaryCCNo(primaryCC.get().getCcNo()); // Set primary CC No
					cc.setOrgId(orgUpdateDto.getCustomerId()); // Set Org ID
				});
				log.info("PrimaryCCN and OrgId updated for all CCs.");
				OrgCC searchCriteria = OrgCC.builder().orgId(orgUpdateDto.getCustomerId()).isDelinked(false).build();
				List<OrgCC> existingOrgCCList = webClient.getActiveCCDetails(searchCriteria);
				log.info("existingOrgCCList : {}", existingOrgCCList);
				log.info("going to check if a new CC already exists.");
				List<String> newCCList = new ArrayList<>();
				for (OrgCC orgCC : orgCCList) {
					if (orgCC.getId() == null) {
						log.info("its a new CC.");
						newCCList.add(orgCC.getCcNo());
						orgCC.setWpsStatus(OrgWpsStatus.PENDING);
						orgCC.setM2pEntityId(orgCC.getCcNo());
					}
				}
				log.info("newCCList : {}", newCCList);
				if (!CollectionUtils.isEmpty(newCCList)) {
					List<OrgCC> duplicateCCList = webClient.checkForDuplicateCC(newCCList,
							orgUpdateDto.getCustomerProfile().getUserSubType().name());
					if (duplicateCCList == null) {
						log.info("could not fetch duplicateCCList.");
						return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
					}
					if (!CollectionUtils.isEmpty(duplicateCCList)) {
						log.info("duplicate CC found.");
						return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
					}
				}
				log.info("request validated. no duplicate CC found.");
				updateDetails.setCcList(orgCCList);
				updateDetails.setExistingCcList(existingOrgCCList);
				orgUpdateDetailDto.setUpdateDetails(updateDetails);
			}
		}

		// for KYC document i.e; CR, dont update details without ticketing
		if (isSelfAgent(agentId, channel, orgUpdateDto.getCustomerId())
				&& StringUtils.isNotEmpty(orgUpdateDto.getOrgDetails().getCrNo())
				&& StringUtils.isNotEmpty(orgUpdateDto.getOrgDetails().getCrExpiry())
				&& (orgUpdateDto.getIsCrExpiryResubmit() == null || (orgUpdateDto.getIsCrExpiryResubmit() != null
						&& Boolean.FALSE.equals(orgUpdateDto.getIsCrExpiryResubmit())))) {
			// direct perfom action
			log.info("self agent, So direct update no ticket required");
			return boRequest.performAction(request, orgUpdateDto);
		} else {
			// ticket flow
			log.info("agentId: {}", agentId);
			if (Channel.WEB.equals(channel)) {
				ValidatorUtility.isNotNull(agentId, ResponseCodeConstant.INVALID_AGENT_ID);
				if(orgUpdateDto.getIsCrExpiryResubmit()!=null && Boolean.TRUE.equals(orgUpdateDto.getIsCrExpiryResubmit())) {
					orgUpdateDto.setRequestType(BORequestType.MERCHANT_CR_EXPIRY_UPDATE);
				}
			}
				
			
			log.info("checking for pending ticket");
			SearchUserTicketDTO searchTicketDto = SearchUserTicketDTO.builder()
					.ticketCategory(orgUpdateDto.getRequestType().name()).categoryType("ALL")
					.ticketStatus(ApplicationConstants.PENDING_STATUS).customerId(orgUpdateDto.getCustomerId()).build();
			List<TicketDetailsModel> tickets = ticketDetailsRepository.searchTickets(searchTicketDto);
			if (!CollectionUtils.isEmpty(tickets)) {
				log.info("Pending ticket already found in system with ticketId: {}", tickets.get(0).getTicketId());
				throw new ValidationException(ResponseCodeConstant.TICKET_ALREADY_PRESENT,
						new Object[] { orgUpdateDto.getRequestType(), String.valueOf(tickets.get(0).getTicketId())});
			}
			log.info("No pending ticket for {} for {}", orgUpdateDto.getCustomerId(), orgUpdateDto.getRequestType());

			log.info("creating ticket");
			SaveCistDTO cistDTO = createTicket(request, orgUpdateDto, orgUpdateDto.getCustomerProfile());
			SaveTicketResponse saveTicketResponse = ticketDetailsRepository.saveTicket(cistDTO);
			log.info("TicketId generated is:{},techUserId:{}",saveTicketResponse.getTicketId(),saveTicketResponse.getTechUserId());
			orgUpdateDto.setSaveTicketResponse(saveTicketResponse);
			validateCRExpiryUpdateRequest(orgUpdateDto,saveTicketResponse);
			if (Boolean.TRUE.equals(orgUpdateDto.getIsAutoApproved())) {
				log.info("performing action due to autoapproved case");
				return boRequest.performAction(request, orgUpdateDto);
			}

			return responseDTOBuilder.build(ResponseCodeConstant.TICKET_SUCCESS_RESPONSE,
					new Object[] { String.valueOf(saveTicketResponse.getTicketId()) });
		}
	}

	private void validateCRExpiryUpdateRequest(OrgUpdateDto orgUpdateDto, SaveTicketResponse saveTicketResponse) {
		if (orgUpdateDto.getOrgDetails() != null && orgUpdateDto.getOrgDetails().getCrExpiry() != null
				&& orgUpdateDto.getOrgDetails().getCrNo() != null && orgUpdateDto.getIsCrExpiryResubmit() != null
				&& Boolean.TRUE.equals(orgUpdateDto.getIsCrExpiryResubmit())) {
			CustomerKyc oldCustomerKyc = customerKycRepository
					.findFirstByCustomerIdOrderByCreationDateTimeDesc(orgUpdateDto.getCustomerId());
			Map<String, Object> kycUpdates = new HashMap<>();
			kycUpdates.put("isEnabled", Boolean.FALSE);
			customerKycRepository.update(oldCustomerKyc, kycUpdates);
			CustomerKyc newCustomerKyc = CustomerKyc.builder().customerId(oldCustomerKyc.getCustomerId())
					.kycStatus(KycStatus.PENDING).kycType(oldCustomerKyc.getKycType())
					.userType(oldCustomerKyc.getUserType())
					.ridExpiryDate(
							DateUtility.getSqlDate(orgUpdateDto.getOrgDetails().getCrExpiry(), DateUtility.DD_MM_YYYY))
					.residentId(orgUpdateDto.getOrgDetails().getCrNo()).isEnabled(Boolean.TRUE)
					.ticketType(BORequestType.MERCHANT_CR_EXPIRY_UPDATE.name())
					.kycTicketId(String.valueOf(saveTicketResponse.getTicketId())).build();
			log.info("created new  kyc Instance : {}",newCustomerKyc);
			MerchantCoreMasterData masterData = MerchantCoreMasterData.builder().customerKyc(newCustomerKyc).build();
			webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData);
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

		if (orgUpdateDto.getOrgDetails() != null && orgUpdateDto.getOrgDetails().getCrExpiry() != null
				&& orgUpdateDto.getOrgDetails().getCrNo() != null && orgUpdateDto.getIsCrExpiryResubmit() != null
				&& Boolean.TRUE.equals(orgUpdateDto.getIsCrExpiryResubmit())) {
			cistDTO.setTicketCategory(BORequestType.MERCHANT_CR_EXPIRY_UPDATE.name());
			cistDTO.setRequestDescription("Updating expired organisation kyc of CR");
			module = ApplicationConstants.CR_EXPIRY_RESUBMIT_MODULE;
		} else if (orgUpdateDto!=null && BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION.equals(orgUpdateDto.getRequestType())) {
			module = ApplicationConstants.MERCHANT_FUN_MODIDICATION_MODULE;
			cistDTO.setTicketCategory(orgUpdateDto.getRequestType().name());
			cistDTO.setRequestDescription("creating Organization fun update ticket");
		}
		else {
			cistDTO.setTicketCategory(orgUpdateDto.getRequestType().name());
			cistDTO.setRequestDescription("creating Organization update ticket");
		}

		cistDTO.setCustomerId(String.valueOf(orgUpdateDto.getCustomerId()));
		cistDTO.setRequesterUserType("CUST");
		cistDTO.setRequestSubject("Organization Account");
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
		log.info("access rights : {}",agentAccessRights);
		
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

	@Override
	public ResponseDTO compareData(HttpServletRequest request, Long ticketId) {

		TicketDTO ticket = webClient.getTicketDetails(CoreAPIConstants.VIEW_TICKET, ticketId, TicketDTO.class);
		ValidatorUtility.isNotNull(ticket, ResponseCodeConstant.INVALID_TICKET_NUMBER);

//		No data found if ticket is closed
		// removing this check so that comparison data for closed tickets can be made for closed tickets as well. 
//		if (!ApplicationConstants.PENDING_STATUS.equalsIgnoreCase(ticket.getTicketStatus())) {
//			CompareDataResponseDto closedTicketResponse= Utility.getObjectFromTicketData(ticket.getTicketData(), CompareDataResponseDto.class);
//			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, closedTicketResponse);
//		}

		String ticketData = ticket.getTicketData();
		ValidatorUtility.isNotNull(ticketData, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		Long customerId = getCustomerIdFromTicket(ticket);
		ValidatorUtility.isNotNull(customerId, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		if (BORequestType.ORGANIZATION_UPDATE.name().equalsIgnoreCase(ticket.getTicketCategory())) {
			return compareOrgUpdateData(customerId, ticketData);
		} else if (BORequestType.ORGANIZATION_BANK_ACCOUNT_UPDATE.name().equalsIgnoreCase(ticket.getTicketCategory())) {
			return compareOrgBankUpdateData(customerId, ticketData);
		} else if (BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION.name()
				.equalsIgnoreCase(ticket.getTicketCategory())) {
			return compareOrgFunctionalityUpdateData(customerId, ticketData);
		}

		log.info("invalid ticket Category: {}", ticket.getTicketCategory());
		return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
	}

	private ResponseDTO compareOrgUpdateData(Long customerId, String ticketData) {
		log.info("compareOrgUpdateData started customerId: {}", customerId);

		OrgUpdateDetailDto orgUpdateDetailDto = Utility.getObjectFromTicketData(ticketData, OrgUpdateDetailDto.class);
		ValidatorUtility.isNotNull(orgUpdateDetailDto, ResponseCodeConstant.INVALID_REQUEST_CODE);

		CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId);
		ValidatorUtility.isNotNull(profile, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		OrganizationDetails organizationDetails = organizationDetailsRepository.findByOrgId(customerId);
		ValidatorUtility.isNotNull(organizationDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		CompareDataResponseDto compareDataResponseDto = new CompareDataResponseDto();
		if (orgUpdateDetailDto.getUpdateDetails() != null) {
			compareDataResponseDto.setOrgData(
					setOldAndNewOrgData(profile, organizationDetails, orgUpdateDetailDto.getUpdateDetails()));
		}

		if (!CollectionUtils.isEmpty(orgUpdateDetailDto.getOrganisationServiceCharge())) {
			List<OrgCommission> serviceCharge = orgCommissionRepository.findAllByOrgCode(String.valueOf(customerId));
			log.info("Searching org service charge/commision for orgid : {} started", customerId);
			List<OrganisationServiceChargeDTO> orgServiceCharge = new ArrayList<>();
			if (!CollectionUtils.isEmpty(serviceCharge)) {
				orgServiceCharge = serviceCharge.stream()
						.map(x -> OrganisationServiceChargeDTO.builder().startRange(x.getSlabStart())
								.endRange(x.getSlabEnd()).vodafoneComm(x.getCommissionValue())
								.commisionType(x.getCommissionType()).vodafoneCommFlat(x.getCommissionValueFlat())
								.commissionSource(x.getCommissionSource())
								.merchantCommissionValue(x.getMerchantCommissionValue())
								.merchantCommissionValueFlat(x.getMerchantCommissionValueFlat())
								.txnType(x.getTxnType())
								.chargedOn(x.getChargedOn()==null ? ChargedOnType.TRANSACTION_AMOUNT : x.getChargedOn())
								.txnSubType(x.getTxnSubType()).build())
						.collect(Collectors.toList());
			}
			compareDataResponseDto.setOldCommisionDetails(orgServiceCharge);
			compareDataResponseDto.setNewCommisionDetails(orgUpdateDetailDto.getOrganisationServiceCharge());
		}

		if (!CollectionUtils.isEmpty(orgUpdateDetailDto.getImageIds())) {
			compareDataResponseDto.setImagesData(getOldNewImages(customerId, orgUpdateDetailDto.getImageIds()));
		}

		if (orgUpdateDetailDto.getAddressOfEst() != null)
			compareDataResponseDto.setAddressOfEst(
					setOldAndNewAddress(customerId, orgUpdateDetailDto.getAddressOfEst(), AddressTypeEnum.PRIMARY));

		if (orgUpdateDetailDto.getAddressOfHq() != null)
			compareDataResponseDto.setAddressOfHq(
					setOldAndNewAddress(customerId, orgUpdateDetailDto.getAddressOfEst(), AddressTypeEnum.SECONDARY));

		if (!CollectionUtils.isEmpty(orgUpdateDetailDto.getSignatories()))
			compareDataResponseDto
					.setSignatories(setOldAndNewSignatories(orgUpdateDetailDto.getSignatories()));

		if (orgUpdateDetailDto.getPowerOfAttorney() != null)
			compareDataResponseDto.setPowerOfAtorney(
					setOldAndNewPowerOfAttorney(orgUpdateDetailDto.getPowerOfAttorney()));

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, compareDataResponseDto);
	}

	private Map<Long, List<OldNewValueDto>> setOldAndNewSignatories(
			List<SignatoryUpdateModel> signatories) {
		Map<Long, List<OldNewValueDto>> map = new HashMap<>();
		for (SignatoryUpdateModel signatoryUpdateModel : signatories) {
			if (signatoryUpdateModel.getAuthSignId() != null) {
				List<OldNewValueDto> list = getComparisionOfSignatory(signatoryUpdateModel);
				if (!CollectionUtils.isEmpty(list))
					map.put(signatoryUpdateModel.getAuthSignId(), list);
			}
		}
		return map.isEmpty() ? null : map;
	}

	private List<OldNewValueDto> setOldAndNewPowerOfAttorney(SignatoryUpdateModel powerOfAttorney) {
		List<OldNewValueDto> list = new ArrayList<>();
		if (powerOfAttorney.getAuthSignId() != null) {
			list = getComparisionOfSignatory(powerOfAttorney);
		}
		return CollectionUtils.isEmpty(list) ? null : list;
	}

	private List<OldNewValueDto> getComparisionOfSignatory(SignatoryUpdateModel signatoryDto) {
		List<OldNewValueDto> list = new ArrayList<>();
		Agent signatory = agentRepository.findById(signatoryDto.getAuthSignId());
		if (signatory == null)
			return list;
		Map<String, Object> map = Utility.getMapOfObject(signatoryDto);
		for (Entry<String, Object> entry : map.entrySet()) {
			if (entry.getValue() == null || signatoryIgnoreFields.contains(entry.getKey()))
				continue;
			Object oldValue = getFieldValue(signatory, entry.getKey());
			if (oldValue instanceof Enum)
				oldValue = String.valueOf(oldValue);
			if (entry.getValue().equals(oldValue))
				continue;
			list.add(new OldNewValueDto(entry.getKey(), oldValue, entry.getValue()));
		}
		
		if(signatoryDto.getDob()!=null) {
			Timestamp dob = DateUtility.getTimestampFromLong(signatoryDto.getDob());
			if (dob != null && !dob.equals(signatory.getDob()))
				list.add(new OldNewValueDto("dob", signatory.getDob(), dob));
		}

		addIdDetailsFields(signatory, signatoryDto, list);

		return list;
	}

	private void addIdDetailsFields(Agent signatory, SignatoryUpdateModel signatoryDto, List<OldNewValueDto> list) {
		if (signatoryDto.getIdDetails() == null)
			return;

		IdDetail idDetail = signatoryDto.getIdDetails();
//		Do no remove these null checks for sonar bugs 
		if (idDetail.getIdType()!=null && !idDetail.getIdType().equals(signatory.getIdType()))
			list.add(new OldNewValueDto("idType", signatory.getIdType(), idDetail.getIdType()));
		if (idDetail.getIdNumber()!=null && !idDetail.getIdNumber().equals(signatory.getIdNumber()))
			list.add(new OldNewValueDto("idNumber", signatory.getIdNumber(), idDetail.getIdNumber()));
		if (idDetail.getVisaNumber() != null && !idDetail.getVisaNumber().equals(signatory.getVisaNumber()))
			list.add(new OldNewValueDto("visaNumber", signatory.getVisaNumber(), idDetail.getVisaNumber()));
		Timestamp newIdExpiry = DateUtility.getTimestampFromLong(idDetail.getIdExpiry());
		if (newIdExpiry != null && !newIdExpiry.equals(signatory.getIdExpiry()))
			list.add(new OldNewValueDto("idExpiry", signatory.getIdExpiry(), newIdExpiry));
		if (idDetail.getVisaExpiry() != null) {
			Timestamp newVisaExpiry = DateUtility.getTimestampFromLong(idDetail.getVisaExpiry());
			if (newVisaExpiry != null && !newVisaExpiry.equals(signatory.getVisaExpiry()))
				list.add(new OldNewValueDto("visaExpiry", signatory.getVisaExpiry(), newVisaExpiry));
		}

	}

	private OldNewValueDto getOldNewImages(Long customerId, List<String> imageIds) {
	    List<ImageDTO> images = imageRepository.findByImageIdsIn(imageIds);
	    if (!CollectionUtils.isEmpty(images)) {
	        log.info("images are present");
	        List<ImageType> imageTypes = images.stream().map(ImageDTO::getImageType).collect(Collectors.toList());
	        List<ImageDTO> oldImages = imageRepository.findByCustomerIdAndImageTypeIn(customerId, imageTypes);
	        List<ImageResponseDTO> oldImageMap = new ArrayList<>();
	        List<ImageResponseDTO> newImageMap = new ArrayList<>();
	        
			for (int i = 0; i < oldImages.size(); i++) {

				ImageResponseDTO imageResponse = ImageResponseDTO.builder().fileType(oldImages.get(i).getFileType())
						.imageType(oldImages.get(i).getImageType()).imageId(String.valueOf(oldImages.get(i).getImageId())).build();

				oldImageMap.add(imageResponse);
			}
	        
			for (int i = 0; i < imageIds.size(); i++) {
				int index = i;
				ImageDTO newImage = images.stream()
						.filter(img -> imageIds.get(index).equals(String.valueOf(img.getImageId()))).findFirst()
						.orElse(null);
				if (newImage != null) {
					ImageResponseDTO imageResponse = ImageResponseDTO.builder().fileType(newImage.getFileType())
							.imageType(newImage.getImageType()).imageId(String.valueOf(newImage.getImageId())).build();

					newImageMap.add(imageResponse);
				}
				
			}
	        return OldNewValueDto.builder().key("imageIds").oldValue(oldImageMap).newValue(newImageMap).build();
	    }
	    return null;
	}


	private List<OldNewValueDto> setOldAndNewOrgData(CustomerProfile profile, OrganizationDetails organizationDetails,
			OrgUpdateRequestDto updateDetails) {
		List<OldNewValueDto> orgCompareData = new ArrayList<>();
		Map<String, Object> map = Utility.getMapOfObject(updateDetails);
		for (Entry<String, Object> entry : map.entrySet()) {
			if (entry.getValue() == null || "isRfiRequired".equals(entry.getKey()))
				continue;
			log.info("non null key: {}", entry.getKey());
			Object oldValue = null;
			switch (entry.getKey()) {
			case "agentCode":
				oldValue = profile.getAgentCode();
				break;
			case "longitude":
				oldValue = profile.getLongitude();
				break;
			case "latitude":
				oldValue = profile.getLatitude();
				break;
			case "appLanguage":
				oldValue = profile.getAppLanguage();
				break;
			case "isTxnEmailNotificationEnabled":
				oldValue = profile.getIsTxnEmailNotificationEnabled();
				break;
			case "isNotificationEnabled":
				oldValue = profile.getIsNotificationEnabled();
				break;
			case "landline":
				oldValue = profile.getMobile();
				break;
			case "isBiometricPopUp":
				oldValue = profile.getIsBiometricPopUp();
				break;
			case "orgName":
				oldValue= profile.getFirstName();
				break;
			default:
				break;
			}
			
			if("estDate".equals(entry.getKey()) && entry.getValue() instanceof Long) {
				Long estDate= (Long) entry.getValue();
				oldValue= organizationDetails.getDateOfEst();
				entry.setValue(DateUtility.getDateFromLong(estDate, DateUtility.DD_MM_YYYY));
			}
			
			if (oldValue == null)
				oldValue = getFieldValue(organizationDetails, entry.getKey());

			log.info("non null key: {}, oldValue: {}, newValue: {}", entry.getKey(), oldValue, entry.getValue());
			if (oldValue instanceof Enum)
				oldValue = String.valueOf(oldValue);

			if (entry.getValue().equals(oldValue))
				continue;

			OldNewValueDto oldNewValueDto = OldNewValueDto.builder().key(entry.getKey()).newValue(entry.getValue())
					.oldValue(oldValue).build();
			orgCompareData.add(oldNewValueDto);
		}
		return orgCompareData.isEmpty() ? null : orgCompareData;
	}

	private List<OldNewValueDto> setOldAndNewAddress(Long customerId, CustomerAddressDTO addressDto,
			AddressTypeEnum addressType) {
		Address address = addressRepository.findFirstByCustomerIdAndCustomerAddressType(customerId, addressType);
		if (address == null)
			address = new Address();
		List<OldNewValueDto> compareAddressValues = new ArrayList<>();
		if (StringUtils.isNotBlank(addressDto.getCustomerTown())
				&& !addressDto.getCustomerTown().equals(address.getCity()))
			compareAddressValues.add(OldNewValueDto.builder().key("customerTown").oldValue(address.getCity())
					.newValue(addressDto.getCustomerTown()).build());
		if (StringUtils.isNotBlank(addressDto.getCustomerBuildingName())
				&& !addressDto.getCustomerBuildingName().equals(address.getHouseNo()))
			compareAddressValues.add(OldNewValueDto.builder().key("customerBuildingName").oldValue(address.getHouseNo())
					.newValue(addressDto.getCustomerBuildingName()).build());
		if (StringUtils.isNotBlank(addressDto.getCustomerPinCode())
				&& !addressDto.getCustomerPinCode().equals(address.getPinCode()))
			compareAddressValues.add(OldNewValueDto.builder().key("customerPinCode").oldValue(address.getPinCode())
					.newValue(addressDto.getCustomerPinCode()).build());
		if (StringUtils.isNotBlank(addressDto.getZoneNumber())
				&& !addressDto.getZoneNumber().equals(address.getZoneNumber()))
			compareAddressValues.add(OldNewValueDto.builder().key("zoneNumber").oldValue(address.getZoneNumber())
					.newValue(addressDto.getZoneNumber()).build());
		if (StringUtils.isNotBlank(addressDto.getCustomerStreet())
				&& !addressDto.getCustomerStreet().equals(address.getStreetNumber()))
			compareAddressValues.add(OldNewValueDto.builder().key("customerStreet").oldValue(address.getStreetNumber())
					.newValue(addressDto.getCustomerStreet()).build());
		if (StringUtils.isNotBlank(addressDto.getUnitNumber())
				&& !addressDto.getUnitNumber().equals(address.getUnitNumber()))
			compareAddressValues.add(OldNewValueDto.builder().key("unitNumber").oldValue(address.getUnitNumber())
					.newValue(addressDto.getUnitNumber()).build());
		if (StringUtils.isNotBlank(addressDto.getCountry()) && !addressDto.getCountry().equals(address.getCountry()))
			compareAddressValues.add(OldNewValueDto.builder().key("country").oldValue(address.getCountry())
					.newValue(addressDto.getCountry()).build());
		if (StringUtils.isNotBlank(addressDto.getBuildingNumber())
				&& !addressDto.getBuildingNumber().equals(address.getBuildingNumber()))
			compareAddressValues.add(OldNewValueDto.builder().key("buildingNumber")
					.oldValue(address.getBuildingNumber()).newValue(addressDto.getBuildingNumber()).build());
		return compareAddressValues.isEmpty() ? null : compareAddressValues;
	}

	private ResponseDTO compareOrgBankUpdateData(Long customerId, String ticketData) {
		log.info("compareOrgBankUpdateData started customerId: {}", customerId);
		OrgUpdateBankDto orgUpdateBankDto = Utility.getObjectFromTicketData(ticketData, OrgUpdateBankDto.class);
		ValidatorUtility.isNotNull(orgUpdateBankDto, ResponseCodeConstant.INVALID_REQUEST_CODE);

		CompareDataResponseDto compareDataResponseDto = new CompareDataResponseDto();
		if (orgUpdateBankDto.getUpdateBank() != null
				&& orgUpdateBankDto.getUpdateBank().getOrganizationSubAccountType() != null) {
			OrganisationBeneficiaryBank orgBank = organisationBankRepository
					.findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(customerId, true,
							orgUpdateBankDto.getUpdateBank().getOrganizationSubAccountType());
			ValidatorUtility.isNotNull(orgBank, ResponseCodeConstant.NO_DATA_FOUND_CODE);
			List<OldNewValueDto> bankDetails = new ArrayList<>();
			Map<String, Object> map = Utility.getMapOfObject(orgUpdateBankDto.getUpdateBank());
			for (Entry<String, Object> entry : map.entrySet()) {
				if (entry.getValue() == null)
					continue;
				Object oldValue = getFieldValue(orgBank, entry.getKey());
				if (entry.getValue().equals(oldValue))
					continue;
				bankDetails.add(new OldNewValueDto(entry.getKey(), oldValue, entry.getValue()));
			}
			compareDataResponseDto.setBankDetails(bankDetails.isEmpty() ? null : bankDetails);
		}

		if (!CollectionUtils.isEmpty(orgUpdateBankDto.getImageIds()))
			compareDataResponseDto.setImagesData(getOldNewImages(customerId, orgUpdateBankDto.getImageIds()));

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, compareDataResponseDto);
	}

	private ResponseDTO compareOrgFunctionalityUpdateData(Long customerId, String ticketData) {
		log.info("compareOrgFunctionalityUpdateData started customerId: {}", customerId);
		OrgUpdateFunctionalityDto functionalityDto = Utility.getObjectFromTicketData(ticketData,
				OrgUpdateFunctionalityDto.class);
		ValidatorUtility.isNotNull(functionalityDto, ResponseCodeConstant.INVALID_REQUEST_CODE);
		OrganizationDetails organizationDetails = organizationDetailsRepository.findByOrgId(customerId);
		ValidatorUtility.isNotNull(organizationDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		CompareDataResponseDto compareDataResponseDto = new CompareDataResponseDto();
		if (functionalityDto.getFunctionality() != null) {
			Map<String, Object> map = Utility.getMapOfObject(functionalityDto.getFunctionality());
			RolesAccessMapping rolesAccessMapping = rolesAccessMappingRepository
					.findByOrganizationCodeAndIsActive(customerId, true);
			List<OldNewValueDto> functionality = new ArrayList<>();
			if (rolesAccessMapping == null)
				rolesAccessMapping = new RolesAccessMapping();
			for (Entry<String, Object> entry : map.entrySet()) {
				if (entry.getValue() == null)
					continue;
				Object oldValue = null;
				if ("digitalCapabilities".equals(entry.getKey()))
					oldValue = organizationDetails.isDigitalCapabilities();
				else
					oldValue = getFieldValue(rolesAccessMapping, entry.getKey());

				if (entry.getValue().equals(oldValue))
					continue;
				functionality.add(OldNewValueDto.builder().key(entry.getKey()).oldValue(oldValue)
						.newValue(entry.getValue()).build());
			}
			compareDataResponseDto.setFunctionality(functionality.isEmpty() ? null : functionality);
		}

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, compareDataResponseDto);
	}

	private Long getCustomerIdFromTicket(TicketDTO ticket) {
		if (StringUtils.isNumeric(ticket.getCustomerId()))
			return Long.valueOf(ticket.getCustomerId());
		return null;
	}

	private Object getFieldValue(Object object, String fieldName) {
		try {
			Field field = object.getClass().getDeclaredField(fieldName);
			if (field != null) {
				field.setAccessible(true);
				return field.get(object);
			}
		} catch (Exception e) {
			log.info("error in getValueOfField,: {}, : {}", object.getClass().getSimpleName(), fieldName);
		}
		return null;
	}
}
