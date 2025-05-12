package com.finnomo.mw.fetch.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.enums.ChargedOnType;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.OrgBeneficiaryBankAccountDTO;
import com.finnomo.mw.dto.OrgUpdatedData;
import com.finnomo.mw.dto.OrganisationServiceChargeDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SignatoryUpdateDTO;
import com.finnomo.mw.dto.UpdateOrganisationDTO;
import com.finnomo.mw.dto.UpdatedOrgDetailsResponseDTO;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrgCommission;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrgCommissionRepository;
import com.finnomo.mw.repo.OrganisationBankRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

@Service(value = "organisationUpdateService")
public class OrganisationUpdateServiceImpl implements OrganisationUpdateService {

	private static final Logger log = LoggerFactory.getLogger("API_Log");

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private OrganisationBankRepository orgBeneficiaryBankRepo;
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;
	@Autowired
	private AddressRepository customerAddressRepo;
	@Autowired
	private AgentRepository agentRepo;
	@Autowired
	private AgentDetailRepository agentDetailRepo;
	@Autowired
	private OrgCommissionRepository orgCommissionRepository;
	
	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;
	
	@Override
	public ResponseDTO viewOrgUpdatedDetails(HttpServletRequest request,FetchDto fetchDto, String api) {

		ResponseDTO responseDto = null;
		Long requestId = null;
		Long orgCode = fetchDto.getOrganizationId() ==null ? null :Long.valueOf(fetchDto.getOrganizationId());
		Long ticketNumber = fetchDto.getTicketNumber()==null ? null :Long.valueOf(fetchDto.getTicketNumber());
		try {
			requestId = Utility.getRequestId(request);

			if(orgCode==null || ticketNumber==null) return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			// fetch ticket data
			TicketDetailsModel ticketDetail = ticketDetailsRepository.fetchTicketDetails(fetchDto.getTicketNumber(), orgCode, TicketStatus.PENDING.name());

			if (ticketDetail==null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);

			List<OrgUpdatedData> orgUpdateDataList = new ArrayList<>();

			byte[] decodedOutput = Utility.getByteArrFromBase64EncodedStr(ticketDetail.getTicketData());

			// de-serializing ticket data
			Object output = SerializationUtils.deserialize(decodedOutput);
			ObjectMapper ob = new ObjectMapper();

			if (ModuleName.ORGANIZATION_UPDATE.name().equals(ticketDetail.getModuleName())) {

				Map<String, List<OrgUpdatedData>> signatories = new HashMap<>();
				List<OrganisationServiceChargeDTO> oldCommissionDetails =new ArrayList<>(); 
				List<OrganisationServiceChargeDTO> newCommissionDetails =new ArrayList<>();
				UpdateOrganisationDTO orgUpdateDTO = ob.convertValue(output, UpdateOrganisationDTO.class);
				
				responseDto = getOrganizationDetail(requestId, orgUpdateDTO, api, orgUpdateDataList, signatories, oldCommissionDetails, newCommissionDetails);
			} else {

				OrgBeneficiaryBankAccountDTO orgBankAccount = ob.convertValue(output,
						OrgBeneficiaryBankAccountDTO.class);
				responseDto = getOrganizationBankDetail(requestId, orgUpdateDataList, orgBankAccount, api);
			}

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " CompleteOrganisationUpdateDTO encountered errors: {}", api,
					requestId, null, e.getMessage());
			responseDto= responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
		return responseDto;
	}
	
	private ResponseDTO getOrganizationDetail(Long requestId, UpdateOrganisationDTO orgUpdateDTO, String api,
			List<OrgUpdatedData> orgUpdateDataList, Map<String, List<OrgUpdatedData>> signatories, List<OrganisationServiceChargeDTO> oldCommissionDetails, List<OrganisationServiceChargeDTO> newCommissionDetails) {
		ResponseDTO responseDto = null;
		Long customerId = Long.valueOf(orgUpdateDTO.getOrganizationCode());
		try {

			log.info(ApplicationConstants.LOG_PREFIX + " getOldAndNewOrgDetails ", requestId, customerId);

			responseDto = checkOrganisationDetail(requestId, orgUpdateDataList, orgUpdateDTO, api);
			if (responseDto != null) {
				log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationDetail failed, status:{}", requestId,
						customerId, responseDto.getMessage());
				return responseDto;
			}

			responseDto = checkOrganisationAddress(requestId, orgUpdateDataList, orgUpdateDTO, api);
			if (responseDto != null) {
				log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationAddress failed, status:{}", requestId,
						customerId, responseDto.getMessage());
				return responseDto;
			}
			
			responseDto = checkOrganisationAddressHq(requestId, orgUpdateDataList, orgUpdateDTO, api);
			if (responseDto != null) {
				log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationAddress failed, status:{}", requestId,
						customerId, responseDto.getMessage());
				return responseDto;
			}

			responseDto = checkOrganisationProfile(requestId, orgUpdateDataList, orgUpdateDTO, api);
			if (responseDto != null) {
				log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationProfile failed, status:{}", requestId,
						customerId, responseDto.getMessage());
				return responseDto;
			}

			if (orgUpdateDTO.getAgentUpdateDTO() != null) {
				responseDto = checkAgentData(requestId, orgUpdateDataList, orgUpdateDTO, api);
				if (responseDto != null) {
					log.info(ApplicationConstants.LOG_PREFIX + " checkAgentData failed, status:{}", requestId,
							customerId, responseDto.getMessage());
					return responseDto;
				}
			}

			if (!CollectionUtils.isEmpty(orgUpdateDTO.getSignatory())) {
				responseDto = checkOrganisationSignatory(requestId, signatories, orgUpdateDTO, api);
				if (responseDto != null) {
					log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationSingatory failed, status:{}",
							requestId, customerId, responseDto.getMessage());
					return responseDto;
				}
			}

			if (!CollectionUtils.isEmpty(orgUpdateDTO.getOrganisationServiceChargeDTO())) {
				responseDto = checkOrgServiceCharge(requestId, orgUpdateDTO, api, oldCommissionDetails, newCommissionDetails);
				if (responseDto != null) {
					log.info(ApplicationConstants.LOG_PREFIX + " checkOrganisationServiceCharge failed, status:{}",
							requestId, customerId, responseDto.getMessage());
					return responseDto;
				}
			}

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
					createResponseObject(requestId, customerId, orgUpdateDataList, signatories, oldCommissionDetails, newCommissionDetails));

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " getOldAndNewOrgDetails encountered errors: {}", api,
					requestId, null, e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private ResponseDTO getOrganizationBankDetail(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			OrgBeneficiaryBankAccountDTO orgBankAccount, String api) {

		try {

			OrganisationBeneficiaryBank orgBeneficiaryBank = orgBeneficiaryBankRepo
					.findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(
							Long.valueOf(orgBankAccount.getOrganizationCode()), true,
							orgBankAccount.getOrganisationSubAccountType());

			if (!Optional.ofNullable(orgBeneficiaryBank).isPresent()) {
				return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			log.info(ApplicationConstants.LOG_PREFIX, " checkOrganisationBankDetail details {} ", api, requestId,
					orgBankAccount.getOrganizationCode(), orgBeneficiaryBank);

			Class<? extends OrganisationBeneficiaryBank> className = OrganisationBeneficiaryBank.class;

			if (orgBankAccount.getAccountNumber() != null
					&& !orgBankAccount.getAccountNumber().equalsIgnoreCase(orgBeneficiaryBank.getAccountNumber()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("accountNumber").getName(),
						orgBeneficiaryBank.getAccountNumber(), orgBankAccount.getAccountNumber()));

			if (orgBankAccount.getAddressLine1() != null
					&& !orgBankAccount.getAddressLine1().equalsIgnoreCase(orgBeneficiaryBank.getAddressLine1()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("addressLine1").getName(),
						orgBeneficiaryBank.getAddressLine1(), orgBankAccount.getAddressLine1()));

			if (orgBankAccount.getAddressLine2() != null
					&& !orgBankAccount.getAddressLine2().equalsIgnoreCase(orgBeneficiaryBank.getAddressLine2()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("addressLine2").getName(),
						orgBeneficiaryBank.getAddressLine2(), orgBankAccount.getAddressLine2()));

			if (orgBankAccount.getAddressLine3() != null
					&& !orgBankAccount.getAddressLine3().equalsIgnoreCase(orgBeneficiaryBank.getAddressLine3()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("addressLine3").getName(),
						orgBeneficiaryBank.getAccountNumber(), orgBankAccount.getAddressLine3()));

			if (orgBankAccount.getBankName() != null
					&& !orgBankAccount.getBankName().equalsIgnoreCase(orgBeneficiaryBank.getBankName()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("bankName").getName(),
						orgBeneficiaryBank.getBankName(), orgBankAccount.getBankName()));

			if (orgBankAccount.getBeneficiaryName() != null
					&& !orgBankAccount.getBeneficiaryName().equalsIgnoreCase(orgBeneficiaryBank.getBeneficiaryName()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("beneficiaryName").getName(),
						orgBeneficiaryBank.getBeneficiaryName(), orgBankAccount.getBeneficiaryName()));

			if (orgBankAccount.getBranchName() != null
					&& !orgBankAccount.getBranchName().equalsIgnoreCase(orgBeneficiaryBank.getBranchName()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("branchName").getName(),
						orgBeneficiaryBank.getBranchName(), orgBankAccount.getBranchName()));

			if (orgBankAccount.getBranchAddress() != null
					&& !orgBankAccount.getBranchAddress().equalsIgnoreCase(orgBeneficiaryBank.getBranchAddress()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("branchAddress").getName(),
						orgBeneficiaryBank.getBranchAddress(), orgBankAccount.getBranchAddress()));

			if (orgBankAccount.getIBan() != null
					&& !orgBankAccount.getIBan().equalsIgnoreCase(orgBeneficiaryBank.getIBan()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("iBan").getName(),
						orgBeneficiaryBank.getIBan(), orgBankAccount.getIBan()));

			if (orgBankAccount.getOrganisationSubAccountType() != null
					&& !orgBankAccount.getOrganisationSubAccountType().name()
							.equalsIgnoreCase(orgBeneficiaryBank.getOrganizationSubAccountType().name()))
				orgUpdateDataList
						.add(addModifiedData(className.getDeclaredField("organisationSubAccountType").getName(),
								orgBeneficiaryBank.getOrganizationSubAccountType().name(),
								orgBankAccount.getOrganisationSubAccountType().name()));

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
					createResponseObject(requestId, orgBeneficiaryBank.getOrganizationCode(), orgUpdateDataList, null, null, null));

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationBankDetail encountered errors: {}", api,
					requestId, orgBankAccount.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private ResponseDTO checkOrganisationDetail(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			UpdateOrganisationDTO orgUpdateDTO, String api) {
		try {
			OrganizationDetails organizationDetails = organizationDetailsRepo
					.findByOrgId(Long.parseLong(orgUpdateDTO.getOrganizationCode()));

			if (organizationDetails == null)
				return responseDTOBuilder.build(ResponseCodeConstant.NO_CUSTOMER_FOUND_CODE);

			log.info(ApplicationConstants.LOG_PREFIX, " Organisation details {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), organizationDetails);

			Class<? extends OrganizationDetails> className = organizationDetails.getClass();

			if (orgUpdateDTO.getRfiDateOfEst() != null
					&& !DateUtility.getDateFromLong(orgUpdateDTO.getRfiDateOfEst(), DateUtility.DD_MM_YYYY).equalsIgnoreCase(organizationDetails.getDateOfEst()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("dateOfEst").getName(),
						organizationDetails.getDateOfEst(), DateUtility.getDateFromLong(orgUpdateDTO.getRfiDateOfEst(), DateUtility.DD_MM_YYYY)));
			if (orgUpdateDTO.getRfiEstRemarks() != null
					&& !orgUpdateDTO.getRfiEstRemarks().equalsIgnoreCase(organizationDetails.getEstRemarks()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("estRemarks").getName(),
						organizationDetails.getEstRemarks(), orgUpdateDTO.getRfiEstRemarks()));

			if (orgUpdateDTO.getRfiOverseasBranch() != null
					&& !orgUpdateDTO.getRfiOverseasBranch().equalsIgnoreCase(organizationDetails.getOverseasBranch()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("overseasBranch").getName(),
						organizationDetails.getOverseasBranch(), orgUpdateDTO.getRfiOverseasBranch()));

			if (orgUpdateDTO.getRfiPaDeclaration() != null
					&& !orgUpdateDTO.getRfiPaDeclaration().equalsIgnoreCase(organizationDetails.getPaDeclaration()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("paDeclaration").getName(),
						organizationDetails.getPaDeclaration(), orgUpdateDTO.getRfiPaDeclaration()));

			if (orgUpdateDTO.getVatRegNo() != null
					&& !orgUpdateDTO.getVatRegNo().equalsIgnoreCase(organizationDetails.getVatRegNo()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("vatRegNo").getName(),
						organizationDetails.getVatRegNo(), orgUpdateDTO.getVatRegNo()));

			if (orgUpdateDTO.getVatStatus() != null
					&& !orgUpdateDTO.getVatStatus().equalsIgnoreCase(organizationDetails.getVatStatus()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField(ApplicationConstants.VAT_STATUS).getName(),
						organizationDetails.getVatStatus(), orgUpdateDTO.getVatStatus()));

			if (orgUpdateDTO.getSettlementOption() != null && !orgUpdateDTO.getSettlementOption().name()
					.equalsIgnoreCase(organizationDetails.getSettlementOption().name()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("settlementOption").getName(),
						organizationDetails.getSettlementOption().name(), orgUpdateDTO.getSettlementOption().name()));

			if (orgUpdateDTO.getVatStatus() != null
					&& !orgUpdateDTO.getVatStatus().equalsIgnoreCase(organizationDetails.getVatStatus()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField(ApplicationConstants.VAT_STATUS).getName(),
						organizationDetails.getVatStatus(), orgUpdateDTO.getVatStatus()));
			if (orgUpdateDTO.getVatStatus() != null
					&& !orgUpdateDTO.getVatStatus().equalsIgnoreCase(organizationDetails.getVatStatus()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField(ApplicationConstants.VAT_STATUS).getName(),
						organizationDetails.getVatStatus(), orgUpdateDTO.getVatStatus()));
			if (orgUpdateDTO.getVatRegNo() != null
					&& !orgUpdateDTO.getVatRegNo().equalsIgnoreCase(organizationDetails.getVatRegNo()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("vatRegNo").getName(),
						organizationDetails.getVatRegNo(), orgUpdateDTO.getVatRegNo()));
			if (orgUpdateDTO.getNotificationEmail() != null
					&& !orgUpdateDTO.getNotificationEmail().equalsIgnoreCase(organizationDetails.getNotificationEmail()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("notificationEmail").getName(),
						organizationDetails.getNotificationEmail(), orgUpdateDTO.getNotificationEmail()));
			if (orgUpdateDTO.getCcExpiry() != null
					&& !DateUtility.getDateFromLong(orgUpdateDTO.getCcExpiry(), DateUtility.DD_MM_YYYY)
					.equalsIgnoreCase(organizationDetails.getCcExpiry()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("ccExpiry").getName(),
						organizationDetails.getCcExpiry(), DateUtility.getDateFromLong(orgUpdateDTO.getCcExpiry(), DateUtility.DD_MM_YYYY)));
			if (orgUpdateDTO.getCrExpiry() != null
					&& DateUtility.getDateFromLong(orgUpdateDTO.getCrExpiry(), DateUtility.DD_MM_YYYY).equals(organizationDetails.getCrExpiry()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("crExpiry").getName(),
						organizationDetails.getCrExpiry(), DateUtility.getDateFromLong(orgUpdateDTO.getCrExpiry(), DateUtility.DD_MM_YYYY)));
			if (orgUpdateDTO.getCommissionType() != null
					&& !orgUpdateDTO.getCommissionType().name().equalsIgnoreCase(organizationDetails.getCommissionType()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("commissionType").getName(),
						organizationDetails.getCommissionType(), orgUpdateDTO.getCommissionType().name()));
			if (orgUpdateDTO.getOrgSector() != null
					&& !orgUpdateDTO.getOrgSector().equalsIgnoreCase(organizationDetails.getOrgSector()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("orgSector").getName(),
						organizationDetails.getOrgSector(), orgUpdateDTO.getOrgSector()));
			if (orgUpdateDTO.getServiceOffering() != null
					&& !orgUpdateDTO.getServiceOffering().equalsIgnoreCase(organizationDetails.getServiceOffering()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("serviceOffering").getName(),
						organizationDetails.getServiceOffering(), orgUpdateDTO.getServiceOffering()));
			if (orgUpdateDTO.getAverageExpectedTransactions() != null
					&& !orgUpdateDTO.getAverageExpectedTransactions().equalsIgnoreCase(organizationDetails.getAverageExpectedTransactions()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("averageExpectedTransactions").getName(),
						organizationDetails.getAverageExpectedTransactions(), orgUpdateDTO.getAverageExpectedTransactions()));
			if (orgUpdateDTO.getNumberOfBranches() != null
					&& !orgUpdateDTO.getNumberOfBranches().equalsIgnoreCase(organizationDetails.getNoOfBranches()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("noOfBranches").getName(),
						organizationDetails.getNoOfBranches(), orgUpdateDTO.getNumberOfBranches()));
			
			if (orgUpdateDTO.getDigitalCapabilities() != null) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("digitalCapabilities").getName(),
						String.valueOf(organizationDetails.isDigitalCapabilities()), String.valueOf(orgUpdateDTO.getDigitalCapabilities())));
			}
			
			if (orgUpdateDTO.getMerchantUrl() != null) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("merchantUrl").getName(),
						String.valueOf(organizationDetails.getMerchantUrl()), String.valueOf(orgUpdateDTO.getMerchantUrl())));
			}
			
			return null;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationDetail encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO checkOrganisationAddress(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			UpdateOrganisationDTO orgUpdateDTO, String api) {
		try {

			AddressDTO customerAddress = customerAddressRepo.findFirstByCustomerIdAndAddressType(
					Long.valueOf(orgUpdateDTO.getOrganizationCode()), Address.AddressTypeEnum.PRIMARY);

			if (customerAddress == null)
				return responseDTOBuilder.build(ResponseCodeConstant.ADDRESS_NOT_FOUND);

			log.info(ApplicationConstants.LOG_PREFIX, " Organisation address {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), customerAddress);

			Class<? extends AddressDTO> className = customerAddress.getClass();

			if (orgUpdateDTO.getAddressOfEst() != null) {
				if (orgUpdateDTO.getAddressOfEst().getCustomerCity() != null && !orgUpdateDTO.getAddressOfEst()
						.getCustomerCity().equalsIgnoreCase(customerAddress.getCity()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("city").getName(),
							customerAddress.getCity(), orgUpdateDTO.getAddressOfEst().getCustomerCity()));

				if (orgUpdateDTO.getAddressOfEst().getCustomerBuildingName() != null && !orgUpdateDTO.getAddressOfEst()
						.getCustomerBuildingName().equalsIgnoreCase(customerAddress.getHouseNo()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("customerHouseNo").getName(),
							customerAddress.getHouseNo(),
							orgUpdateDTO.getAddressOfEst().getCustomerBuildingName()));

				if (orgUpdateDTO.getAddressOfEst().getCustomerPinCode() != null && !orgUpdateDTO.getAddressOfEst()
						.getCustomerPinCode().equalsIgnoreCase(customerAddress.getPinCode()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("pinCode").getName(),
							customerAddress.getPinCode(), orgUpdateDTO.getAddressOfEst().getCustomerPinCode()));

				if (orgUpdateDTO.getAddressOfEst().getZoneNumber() != null && !orgUpdateDTO.getAddressOfEst()
						.getZoneNumber().equalsIgnoreCase(customerAddress.getZoneNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("zoneNumber").getName(),
							customerAddress.getZoneNumber(), orgUpdateDTO.getAddressOfEst().getZoneNumber()));

				if (orgUpdateDTO.getAddressOfEst().getCustomerStreet() != null && !orgUpdateDTO.getAddressOfEst()
						.getCustomerStreet().equalsIgnoreCase(customerAddress.getStreetNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("streetNumber").getName(),
							customerAddress.getStreetNumber(), orgUpdateDTO.getAddressOfEst().getCustomerStreet()));

				if (orgUpdateDTO.getAddressOfEst().getCountry() != null
						&& !orgUpdateDTO.getAddressOfEst().getCountry().equalsIgnoreCase(customerAddress.getCountry()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("country").getName(),
							customerAddress.getCountry(), orgUpdateDTO.getAddressOfEst().getCountry()));

				if (orgUpdateDTO.getAddressOfEst().getUnitNumber() != null && !orgUpdateDTO.getAddressOfEst()
						.getUnitNumber().equalsIgnoreCase(customerAddress.getUnitNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("unitNumber").getName(),
							customerAddress.getUnitNumber(), orgUpdateDTO.getAddressOfEst().getUnitNumber()));
			}

			return null;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationAddress encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private ResponseDTO checkOrganisationProfile(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			UpdateOrganisationDTO orgUpdateDTO, String api) {
		try {

			CustomerProfile profile = customerProfileRepository
					.findByCustomerId(Long.valueOf(orgUpdateDTO.getOrganizationCode()));

			log.info(ApplicationConstants.LOG_PREFIX, " Organisation profile details {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), profile);

			Class<? extends CustomerProfile> className = profile.getClass();

			if (orgUpdateDTO.getAgentCode() != null) {
				if (orgUpdateDTO.getAgentCode().matches("^[A-Z0-9]*")
						&& !orgUpdateDTO.getAgentCode().equalsIgnoreCase(profile.getAgentCode())) {
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("agentCode").getName(),
							profile.getAgentCode(), orgUpdateDTO.getAgentCode()));
				} else {
					return responseDTOBuilder.build(ResponseCodeConstant.INVALID_AGENT_CODE);
				}
			}

			if (orgUpdateDTO.getLatitude() != null
					&& !orgUpdateDTO.getLatitude().equalsIgnoreCase(profile.getLatitude()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("latitude").getName(),
						profile.getLatitude(), orgUpdateDTO.getLatitude()));

			if (orgUpdateDTO.getLongitude() != null
					&& !orgUpdateDTO.getLongitude().equalsIgnoreCase(profile.getLongitude()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("longitude").getName(),
						profile.getLongitude(), orgUpdateDTO.getLongitude()));

			if (orgUpdateDTO.getOrgMobile() != null
					&& !orgUpdateDTO.getOrgMobile().equalsIgnoreCase(profile.getMobile()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("mobile").getName(),
						profile.getMobile(), orgUpdateDTO.getOrgMobile()));

			if (orgUpdateDTO.getOrgEmail() != null && !orgUpdateDTO.getOrgEmail().equalsIgnoreCase(profile.getEmail()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("email").getName(), profile.getEmail(),
						orgUpdateDTO.getOrgEmail()));

			if (orgUpdateDTO.getOrgName() != null && !orgUpdateDTO.getOrgName().equalsIgnoreCase(profile.getFirstName()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("firstName").getName(), profile.getFirstName(),
						orgUpdateDTO.getOrgName()));
			
			return null;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationProfile encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO checkAgentData(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			UpdateOrganisationDTO orgUpdateDTO, String api) {

		ResponseDTO responseDto = null;
		try {

			Class<? extends AgentDetail> className = AgentDetail.class;
			
			AgentDetail agentDetail=null;
			String username=Utility.fetchUserNameFromCurrentReqSession();
			if(StringUtils.isNotBlank(username))
				agentDetail = agentDetailRepo.findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long.valueOf(orgUpdateDTO.getOrganizationCode()),username,username);
			else
				agentDetail = agentDetailRepo
				.findFirstByCustomerId(Long.valueOf(orgUpdateDTO.getOrganizationCode()));

			if (agentDetail == null)
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_AGENT_DETAILS);

			log.info(ApplicationConstants.LOG_PREFIX, " Agent details {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), agentDetail);

			if (orgUpdateDTO.getAgentUpdateDTO().getUserEmail() != null && !orgUpdateDTO.getAgentUpdateDTO()
					.getUserEmail().equalsIgnoreCase(agentDetail.getEmail()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("agentEmail").getName(),
						agentDetail.getEmail(), orgUpdateDTO.getAgentUpdateDTO().getUserEmail()));
			
			if (orgUpdateDTO.getAgentUpdateDTO().getUserMobile() != null && !orgUpdateDTO.getAgentUpdateDTO()
					.getUserMobile().equalsIgnoreCase(agentDetail.getMobile()))
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("agentMobile").getName(),
						agentDetail.getMobile(), orgUpdateDTO.getAgentUpdateDTO().getUserMobile()));
			
			return responseDto;

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationSignatory encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO checkOrganisationSignatory(Long requestId, Map<String, List<OrgUpdatedData>> signatories,
			UpdateOrganisationDTO orgUpdateDTO, String api) {
		ResponseDTO responseDto = null;
		try {
			List<OrgUpdatedData> orgUpdateDataList = new ArrayList<>();
			Class<? extends Agent> className = Agent.class;

			List<Agent> agentList = agentRepo
					.findAllByOrganisationId(Long.parseLong(orgUpdateDTO.getOrganizationCode()));

			if (!CollectionUtils.isEmpty(agentList)) {
				for (Agent agent : agentList) {
					for (SignatoryUpdateDTO signatoryDTO : orgUpdateDTO.getSignatory()) {
						if (signatoryDTO.getAuthSignId().equals(agent.getId())
								&& Boolean.TRUE.equals(signatoryDTO.getIsRfiRequired())) {

							responseDto = updateSignatoryMap(false, signatoryDTO, orgUpdateDataList, agent,
									className, signatories);
						}
					}
				}
			}
			return responseDto;

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationSignatory encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

	}
	
	private ResponseDTO checkOrganisationAddressHq(Long requestId, List<OrgUpdatedData> orgUpdateDataList,
			UpdateOrganisationDTO orgUpdateDTO, String api) {
		try {

			AddressDTO customerAddress = customerAddressRepo.findFirstByCustomerIdAndAddressType(
					Long.valueOf(orgUpdateDTO.getOrganizationCode()), AddressTypeEnum.SECONDARY);

			if (customerAddress == null)
				return responseDTOBuilder.build(ResponseCodeConstant.ADDRESS_NOT_FOUND);

			log.info(ApplicationConstants.LOG_PREFIX, " Organisation address {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), customerAddress);

			Class<? extends AddressDTO> className = customerAddress.getClass();

			if (orgUpdateDTO.getAddressOfHq() != null) {
				if (orgUpdateDTO.getAddressOfHq().getCustomerCity() != null && !orgUpdateDTO.getAddressOfHq()
						.getCustomerCity().equalsIgnoreCase(customerAddress.getCity()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqCity").getName(),
							customerAddress.getCity(), orgUpdateDTO.getAddressOfHq().getCustomerCity()));

				if (orgUpdateDTO.getAddressOfHq().getCustomerBuildingName() != null && !orgUpdateDTO.getAddressOfHq()
						.getCustomerBuildingName().equalsIgnoreCase(customerAddress.getHouseNo()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqCustomerHouseNo").getName(),
							customerAddress.getHouseNo(),
							orgUpdateDTO.getAddressOfHq().getCustomerBuildingName()));

				if (orgUpdateDTO.getAddressOfHq().getCustomerPinCode() != null && !orgUpdateDTO.getAddressOfHq()
						.getCustomerPinCode().equalsIgnoreCase(customerAddress.getPinCode()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqPinCode").getName(),
							customerAddress.getPinCode(), orgUpdateDTO.getAddressOfHq().getCustomerPinCode()));

				if (orgUpdateDTO.getAddressOfHq().getZoneNumber() != null && !orgUpdateDTO.getAddressOfHq()
						.getZoneNumber().equalsIgnoreCase(customerAddress.getZoneNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqZoneNumber").getName(),
							customerAddress.getZoneNumber(), orgUpdateDTO.getAddressOfHq().getZoneNumber()));

				if (orgUpdateDTO.getAddressOfHq().getCustomerStreet() != null && !orgUpdateDTO.getAddressOfHq()
						.getCustomerStreet().equalsIgnoreCase(customerAddress.getStreetNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqStreetNumber").getName(),
							customerAddress.getStreetNumber(), orgUpdateDTO.getAddressOfHq().getCustomerStreet()));

				if (orgUpdateDTO.getAddressOfHq().getCountry() != null
						&& !orgUpdateDTO.getAddressOfHq().getCountry().equalsIgnoreCase(customerAddress.getCountry()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqCountry").getName(),
							customerAddress.getCountry(), orgUpdateDTO.getAddressOfHq().getCountry()));

				if (orgUpdateDTO.getAddressOfHq().getUnitNumber() != null && !orgUpdateDTO.getAddressOfHq()
						.getUnitNumber().equalsIgnoreCase(customerAddress.getUnitNumber()))
					orgUpdateDataList.add(addModifiedData(className.getDeclaredField("hqUnitNumber").getName(),
							customerAddress.getUnitNumber(), orgUpdateDTO.getAddressOfHq().getUnitNumber()));
			}

			return null;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationAddress encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}
	
	private ResponseDTO checkOrgServiceCharge(Long requestId,
			UpdateOrganisationDTO orgUpdateDTO, String api, List<OrganisationServiceChargeDTO> oldCommissionDetails,
			List<OrganisationServiceChargeDTO> newCommissionDetails) {

		try {
			List<OrgCommission> organisationServiceChargeList = orgCommissionRepository
					.findAllByOrgCode(orgUpdateDTO.getOrganizationCode());

			log.info(ApplicationConstants.LOG_PREFIX, " Organisation Service charge details {} ", api, requestId,
					orgUpdateDTO.getOrganizationCode(), organisationServiceChargeList);
			boolean isModified = false;
			if (!CollectionUtils.isEmpty(organisationServiceChargeList)) {
				if (organisationServiceChargeList.size() == orgUpdateDTO.getOrganisationServiceChargeDTO().size()) {
					for (OrgCommission orgService : organisationServiceChargeList) {
						for (OrganisationServiceChargeDTO orgServiceChargeDTO : orgUpdateDTO
								.getOrganisationServiceChargeDTO()) {

							isModified = checkIfModified(orgServiceChargeDTO, orgService);
							if (!isModified) {
								break;
							}
						}
						if (isModified) {
							break;
						}
					}
				} else {

					isModified = true;

				}

				if (isModified) {
					for (OrgCommission orgService : organisationServiceChargeList) {
						OrganisationServiceChargeDTO orgDTO = new OrganisationServiceChargeDTO();
						orgDTO.setStartRange(orgService.getSlabStart());
						orgDTO.setEndRange(orgService.getSlabEnd());
						orgDTO.setVodafoneComm(orgService.getCommissionValue());
						orgDTO.setVodafoneCommFlat(orgService.getCommissionValueFlat());
						orgDTO.setCommisionType(orgService.getCommissionType());
						orgDTO.setCommissionSource(orgService.getCommissionSource());
						orgDTO.setMerchantCommissionValue(orgService.getMerchantCommissionValue());
						orgDTO.setMerchantCommissionValueFlat(orgService.getMerchantCommissionValueFlat());
						orgDTO.setTxnSubType(orgService.getTxnSubType());
						orgDTO.setTxnType(orgService.getTxnType());
						orgDTO.setChargedOn(orgService.getChargedOn()==null? ChargedOnType.TRANSACTION_AMOUNT : orgService.getChargedOn());
						oldCommissionDetails.add(orgDTO);
					}
					for (OrganisationServiceChargeDTO orgServiceChargeDTO : orgUpdateDTO
							.getOrganisationServiceChargeDTO()) {
						newCommissionDetails.add(orgServiceChargeDTO);
					}
				}
			} else {
				for (OrganisationServiceChargeDTO orgServiceChargeDTO : orgUpdateDTO
						.getOrganisationServiceChargeDTO()) {
					newCommissionDetails.add(orgServiceChargeDTO);
				}
			}
			return null;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " checkOrganisationServiceCharge encountered errors: {}", api,
					requestId, orgUpdateDTO.getOrganizationCode(), e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

	}
	
	private Object createResponseObject(Long requestId, Long customerId, List<OrgUpdatedData> orgUpdateDataList,
			Map<String, List<OrgUpdatedData>> signatories, List<OrganisationServiceChargeDTO> oldCommissionDetails, List<OrganisationServiceChargeDTO> newCommissionDetails) {
		log.info(
				ApplicationConstants.LOG_PREFIX
						+ " createResponseObject , orgUpdateDataList size :{}, signatories size :{}, orgServiceCharge : {}",
				requestId, customerId,
				Optional.ofNullable(orgUpdateDataList).isPresent() ? orgUpdateDataList.size() : 0,
				Optional.ofNullable(signatories).isPresent() ? signatories.size() : 0);
		
		return UpdatedOrgDetailsResponseDTO.builder().orgUpdateDataList(orgUpdateDataList).signatories(signatories).oldCommissionDetails(oldCommissionDetails)
				.newCommissionDetails(newCommissionDetails).build();

	}
	
	public OrgUpdatedData addModifiedData(String key, String oldValue, String newValue) {
		return OrgUpdatedData.builder().key(key).oldValue(oldValue).newValue(newValue).build();
	}
	
	private ResponseDTO updateSignatoryMap(boolean isModified, SignatoryUpdateDTO signatoryDTO,
			List<OrgUpdatedData> orgUpdateDataList, Agent signatory, Class<? extends Agent> className,
			Map<String, List<OrgUpdatedData>> signatories) {

		try {
			if (signatoryDTO.getRfiCountryOfBirth() != null
					&& !signatoryDTO.getRfiCountryOfBirth().equalsIgnoreCase(signatory.getRfiCountryOfBirth())) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("rfiCountryOfBirth").getName(),
						signatory.getRfiCountryOfBirth(), signatoryDTO.getRfiCountryOfBirth()));
				isModified = true;
			}

			if (signatoryDTO.getRfiCountryOfResidence() != null && !signatoryDTO.getRfiCountryOfResidence()
					.equalsIgnoreCase(signatory.getRfiCountryOfResidence())) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("rfiCountryOfResidence").getName(),
						signatory.getRfiCountryOfResidence(), signatoryDTO.getRfiCountryOfResidence()));
				isModified = true;
			}

			if (signatoryDTO.getRfiCountryOfStudy() != null
					&& !signatoryDTO.getRfiCountryOfStudy().equalsIgnoreCase(signatory.getRfiCountryOfStudy())) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("rfiCountryOfStudy").getName(),
						signatory.getRfiCountryOfStudy(), signatoryDTO.getRfiCountryOfStudy()));
				isModified = true;
			}

			if (signatoryDTO.getRfiOtherNames() != null
					&& !signatoryDTO.getRfiOtherNames().equalsIgnoreCase(signatory.getRfiOtherNames())) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("rfiOtherNames").getName(),
						signatory.getRfiOtherNames(), signatoryDTO.getRfiOtherNames()));
				isModified = true;
			}

			if (signatoryDTO.getRfiProfession() != null
					&& !signatoryDTO.getRfiProfession().equalsIgnoreCase(signatory.getRfiProfession())) {
				orgUpdateDataList.add(addModifiedData(className.getDeclaredField("rfiProfession").getName(),
						signatory.getRfiProfession(), signatoryDTO.getRfiProfession()));
				isModified = true;
			}

			if (isModified)
				signatories.put(signatoryDTO.getAuthSignId().toString(), orgUpdateDataList);

			return null;

		} catch (NoSuchFieldException e) {
			log.error(
					ApplicationConstants.LOG_PREFIX
							+ " updateSignatoryMap encountered errors, NoSuchFieldException : {}",
					null, null, null, e.getMessage());

			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " updateSignatoryMap encountered errors, Exception : {}", null,
					null, null, e.getMessage());

			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

	}
	
	private boolean checkIfModified(OrganisationServiceChargeDTO orgServiceChargeDTO,
			OrgCommission orgService) {
		if (orgServiceChargeDTO.getStartRange() != null
				&& !orgServiceChargeDTO.getStartRange().equals(orgService.getSlabStart())) {
			return true;
		}
		if (orgServiceChargeDTO.getEndRange() != null
				&& !orgServiceChargeDTO.getEndRange().equals(orgService.getSlabEnd())) {
			return true;
		}
		if (orgServiceChargeDTO.getVodafoneComm() != null
				&& !orgServiceChargeDTO.getVodafoneComm().equals(orgService.getCommissionValue())) {
			return true;
		}
		if (orgServiceChargeDTO.getVodafoneCommFlat() != null
				&& !orgServiceChargeDTO.getVodafoneCommFlat().equals(orgService.getCommissionValueFlat())) {
			return true;
		}
		if(orgServiceChargeDTO.getMerchantCommissionValue() != null
				&& !orgServiceChargeDTO.getMerchantCommissionValue().equals(orgService.getMerchantCommissionValue())) {
			return true;
		}
		if(orgServiceChargeDTO.getMerchantCommissionValueFlat() != null
				&& !orgServiceChargeDTO.getMerchantCommissionValueFlat().equals(orgService.getMerchantCommissionValueFlat())) {
			return true;
		}
		if (orgServiceChargeDTO.getCommissionSource() != null
				&& !orgServiceChargeDTO.getCommissionSource().equals(orgService.getCommissionSource())) {
			return true;
		}
		return orgServiceChargeDTO.getCommisionType() != null
				&& !orgServiceChargeDTO.getCommisionType().equals(orgService.getCommissionType());
	}
	
}