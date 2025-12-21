package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.MerchantCoreMasterData;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.OrgUpdateRequestDto;
import com.finnomo.mw.dto.OrganisationServiceChargeDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SignatoryModel;
import com.finnomo.mw.dto.SignatoryModel.SignatoryUserType;
import com.finnomo.mw.dto.SignatoryUpdateModel;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.ChargedOnType;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields.RFIField;
import com.finnomo.mw.model.OrgCommission;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.repo.OrgCommissionRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class UpdateOrgDetailRequestService extends BORequest {

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private RfiService rfiService;

	@Autowired
	private AgentRepository agentRepository;

	@Autowired
	OrgCommissionRepository orgCommissionRepository;
	
	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Autowired
	private AmlCallService amlCallService;

	@Value("${max.shareholder.size}")
	private Integer maxShareholderSize;

	@Override
	public void validateBoRequest(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateDetailDto orgUpdateDetailDto = getDTO(orgUpdateDto);
		// if (Utility.isAllNull(orgUpdateDetailDto.getUpdateDetails(), orgUpdateDetailDto.getAddressOfEst(),
		// 		orgUpdateDetailDto.getAddressOfHq(), orgUpdateDetailDto.getSignatories(),
		// 		orgUpdateDetailDto.getPowerOfAttorney())) {
		// 	log.info("all fields are null");
		// 	throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		// }

		validateCustomerProfile(orgUpdateDto, UserType.ORGANIZATION);
		orgUpdateDetailDto.setOrgDetails(validateOrganizationDetails(orgUpdateDto.getCustomerId()));
		if (CollectionUtils.isNotEmpty(orgUpdateDetailDto.getImageIds())) {
			log.info("validating images");
			imageService.validateImages(orgUpdateDetailDto.getImageIds());
		}
		List<SignatoryUpdateModel> shareholderList = orgUpdateDetailDto.getShareholders();
		if (CollectionUtils.isNotEmpty(shareholderList) && shareholderList.size() > maxShareholderSize) {
			log.info("shareholderList size is more than : {}", maxShareholderSize);
			throw new OnboardException(ResponseCodeConstant.SHAREHOLDER_LIMIT_EXCEEDED);

		}
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateDetailDto orgUpdateDetailDto = getDTO(orgUpdateDto);
		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		OrganizationDetails orgDetails = orgUpdateDetailDto.getOrgDetails();
		List<SignatoryUpdateModel> signatories = orgUpdateDetailDto.getSignatories();
		SignatoryUpdateModel powerOfAttorney = orgUpdateDetailDto.getPowerOfAttorney();
		List<OrganisationServiceChargeDTO> orgServiceCharge = orgUpdateDetailDto.getOrganisationServiceCharge();
		MerchantCoreMasterData masterData = MerchantCoreMasterData.builder().build();
		AgentDetail currAdminAgent = null;
		boolean isAdminAgentUpdated = false;
		boolean callSignatoryShareholderAmlCheck = false;
		List<SignatoryUpdateModel> shareholders = orgUpdateDetailDto.getShareholders();
		
		if (CollectionUtils.isNotEmpty(orgUpdateDetailDto.getImageIds())) {
			log.info("mapping imageIds");
			imageService.saveCustomerImages(orgUpdateDetailDto.getCustomerId(), orgUpdateDetailDto.getImageIds());
		}

		if (updateDetails!=null && Boolean.TRUE.equals(updateDetails.getIsRfiRequired())) {
			log.info("updating rfi for org: {}", orgUpdateDetailDto.getCustomerId());
			updateRfiForOrg(request, orgUpdateDetailDto);
			log.info("updated rfi for org: {}", orgUpdateDetailDto.getCustomerId());
		}

		log.info("updating rfi for signatories: {}", orgUpdateDetailDto.getCustomerId());
		if (CollectionUtils.isNotEmpty(orgUpdateDetailDto.getSignatories()))
			updateRfiForSignatories(request, orgUpdateDetailDto.getSignatories());
		if (orgUpdateDetailDto.getPowerOfAttorney() != null) {
			List<SignatoryUpdateModel> poaList = new ArrayList<>();
			poaList.add(orgUpdateDetailDto.getPowerOfAttorney());
			updateRfiForSignatories(request, poaList);
		}

		log.info("updated rfi for signatories: {}", orgUpdateDetailDto.getCustomerId());

		if (updateDetails != null) {
			log.info("updating org Details: {}", updateDetails);
			NonNullBeanUtil.copyProperties(updateDetails, orgDetails);
			if (updateDetails.getEstDate() != null)
				orgDetails
						.setDateOfEst(DateUtility.getDateFromLong(updateDetails.getEstDate(), DateUtility.DD_MM_YYYY));
//			if (updateDetails.getCcExpiry() != null && !updateDetails.getCcExpiry().contains("-") )
//				orgDetails
			//						.setCcExpiry(DateUtility.getDateFromLong(Long.parseLong(updateDetails.getCcExpiry()), DateUtility.DD_MM_YYYY));

			if(StringUtils.isNotBlank(updateDetails.getAdminAgentEmail())) {
				log.info("updated AdminAgent for org: {} started", orgUpdateDetailDto.getCustomerId());
				currAdminAgent = agentDetailRepository.findAdminAgent(orgDetails.getOrgId());
				isAdminAgentUpdated = updateAdminAgent(masterData,orgDetails,updateDetails.getAdminAgentEmail());
				log.info("updated AdminAgent for org: {} completed", orgUpdateDetailDto.getCustomerId());

			}
			if(CollectionUtils.isNotEmpty(updateDetails.getCcList()))
			{
				log.info("setting primary cc details in orgDetails");
				Optional<OrgCC> primaryCC = updateDetails.getCcList().stream()
						.filter(orgCC -> Boolean.TRUE.equals(orgCC.getIsPrimary())) 
						.findFirst();
				orgDetails.setCcEstablishmentNumber(primaryCC.get().getCcNo());
				orgDetails.setCcExpiry(primaryCC.get().getCcExpiry());
				log.info("primary cc details set.");
			}
			masterData.setOrganizationDetails(orgDetails);
		}

		if (orgUpdateDetailDto.getAddressOfEst() != null) {
			Address address = addressRepository.findFirstByCustomerIdAndCustomerAddressTypeAndUserType(
					orgUpdateDetailDto.getCustomerId(), AddressTypeEnum.PRIMARY, AddressUserType.ORGANIZATION);
			log.info("fetched primary address : {}",address);
			if (address == null)
				address = Address.builder().customerId(orgUpdateDetailDto.getCustomerId())
						.addressType(AddressTypeEnum.PRIMARY).userType(AddressUserType.ORGANIZATION).build();

			log.info("updating primary address: {}",address);
			updateAddressFields(orgUpdateDetailDto.getAddressOfEst(), address);
			masterData.addOrgAddress(address);
		}

		if (orgUpdateDetailDto.getAddressOfHq() != null) {
			Address address = addressRepository.findFirstByCustomerIdAndCustomerAddressTypeAndUserType(
					orgUpdateDetailDto.getCustomerId(), AddressTypeEnum.SECONDARY, AddressUserType.ORGANIZATION);
			log.info("fetched secondary address : {}",address);
			if (address == null)
				address = Address.builder().customerId(orgUpdateDetailDto.getCustomerId())
						.addressType(AddressTypeEnum.SECONDARY).userType(AddressUserType.ORGANIZATION).build();

			log.info("updating secondary address: {}",address);
			updateAddressFields(orgUpdateDetailDto.getAddressOfHq(), address);
			masterData.addOrgAddress(address);
		}

		if (CollectionUtils.isNotEmpty(signatories)) {
			log.info("updating signatory");
			for (SignatoryUpdateModel signatory : signatories) {
				if (signatory.getAuthSignId() == null) {
					log.info("New signatory will be added");
					callSignatoryShareholderAmlCheck = true;
				}
				createSignatoryModel(signatory, masterData, orgUpdateDetailDto.getCustomerId(),
						SignatoryUserType.SIGNATORY);
			}
		}

		if (powerOfAttorney != null) {
			log.info("updating POWER_OF_ATTORNEY");
			createSignatoryModel(powerOfAttorney, masterData, orgUpdateDetailDto.getCustomerId(),
					SignatoryUserType.POWER_OF_ATTORNEY);
		}
		if (CollectionUtils.isNotEmpty(orgServiceCharge))
			updateOrgServiceCharge(orgServiceCharge, orgUpdateDetailDto.getCustomerId(), masterData);
		updateCustomerProfile(orgUpdateDetailDto, masterData);

		updateCrDetailsInKyc(orgUpdateDetailDto, masterData);

		if (CollectionUtils.isNotEmpty(shareholders)) {
			log.info("updating shareholders");
			for (SignatoryUpdateModel shareholder : shareholders) {
				if (shareholder.getAuthSignId() == null) {
					log.info("New shareholder will be added");
					callSignatoryShareholderAmlCheck = true;
				}
				createSignatoryModel(shareholder, masterData, orgUpdateDetailDto.getCustomerId(),
						SignatoryUserType.SHAREHOLDER);
			}
		}

		ResponseDTO response = webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData);
		if(currAdminAgent!=null && isAdminAgentUpdated) {
			log.info("update current admin agent");
			currAdminAgent.setIsAdmin(Boolean.FALSE);
			agentDetailRepository.save(currAdminAgent);
		}
		
		//wps pdd changes
		log.info("going for m2p call.");
		List<OrgCC> orgCCListToUpdate;
		List<OrgCC> existingOrgCCList;
		if(updateDetails!=null && CollectionUtils.isNotEmpty(updateDetails.getCcList()))
		{
			orgCCListToUpdate=updateDetails.getCcList();
			existingOrgCCList=updateDetails.getExistingCcList();
			log.info("orgCCListToUpdate : {} ---existingOrgCCList  : {}",orgCCListToUpdate,existingOrgCCList);
			log.info("going to save update CC list.");
			ResponseDTO updateAndSaveCCResp = webClient.updateAndSaveCC(orgCCListToUpdate,existingOrgCCList);
			log.info("updateAndSaveCCResp : {}",updateAndSaveCCResp);
			if(updateAndSaveCCResp==null || ResponseCodeConstant.SUCCESS_CODE!=updateAndSaveCCResp.getStatusCode())
			{
				log.info("unable to updateAndSaveCC.");
				return updateAndSaveCCResp;
			}
			log.info("CCs updated successfully.");
			for(OrgCC orgCC : orgCCListToUpdate)
			{
				if(orgCC.getId()==null)
				{
					log.info("its a new CC.");
					webClient.manualWpsSubmit(request,orgCC);
				}
			}
			log.info("going to call registration to check and update entities at m2p.");
			webClient.checkAndUpdateM2PEntities(request,orgUpdateDto.getCustomerId());
		}
		amlCallForSignatoryShareHolderAddition(response,request, callSignatoryShareholderAmlCheck, orgDetails.getOrgId());
		return response != null ? responseDTOBuilder.build(response.getStatusCode())
				: responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE, "Issue at CORE");
	}

	private void updateCrDetailsInKyc(OrgUpdateDetailDto orgUpdateDetailDto, MerchantCoreMasterData masterData) {
		log.info("updateCRDetails for customerId: {}", orgUpdateDetailDto.getCustomerId());
		if (orgUpdateDetailDto.getUpdateDetails() == null)
			return;
		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		if (StringUtils.isNotBlank(updateDetails.getCrNo()) && StringUtils.isNotBlank(updateDetails.getCrExpiry())) {
			try {
				log.info("Both CR no and CR expiry is present: {}", updateDetails.getCrNo(),
						updateDetails.getCrExpiry());
				CustomerKyc customerKyc = customerKycRepository
						.findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(
								orgUpdateDetailDto.getCustomerId(), true);
				if (customerKyc == null) {
					log.info("no Kyc for customerId: {}", orgUpdateDetailDto.getCustomerId());
					return;
				}
				Date crExpiryDate = getDate(updateDetails.getCrExpiry());
				if (crExpiryDate == null) {
					log.info("invalid date format crExpiry: {}", updateDetails.getCrExpiry());
					return;
				}

				customerKyc.setResidentId(updateDetails.getCrNo());
				customerKyc.setRidExpiryDate(DateUtility.getSqlDateFromUtilDate(crExpiryDate));
				customerKyc.setKycStatus(KycStatus.SUCCESS);
				masterData.setCustomerKyc(customerKyc);
			} catch (Exception e) {
				log.info("error in updateCrDetails: {}, stackTrace: {}", e.getMessage(),
						ExceptionUtils.getStackTrace(e));
			}
		}

	}

	private Date getDate(String crExpiry) {
		int index = crExpiry.indexOf('-');
		if (index == 2)
			return DateUtility.getDateFromString(crExpiry, DateUtility.DD_MM_YYYY);
		else if (index == 4)
			return DateUtility.getDateFromString(crExpiry, DateUtility.YYYY_MM_DD);
		return null;
	}

	private void updateOrgServiceCharge(List<OrganisationServiceChargeDTO> orgServiceCharge, Long customerId,
			MerchantCoreMasterData masterData) {
		List<OrgCommission> serviceCharge = orgCommissionRepository.findAllByOrgCode(String.valueOf(customerId));
		if (!CollectionUtils.isEmpty(serviceCharge)) {
			log.info("Deleting existing serviceCharge for orgId : {}", customerId);
			for (OrgCommission orgCharge : serviceCharge) {
				try {
					orgCommissionRepository.delete(orgCharge.getId());
				} catch (Exception e) {
					log.error("failed to delete existing serviceCharge , reason :  {}", e.getLocalizedMessage());
				}
			}

		}

		List<OrgCommission> updatedServiceCharge = orgServiceCharge.stream().map(orgServiceChargeDTO ->

		OrgCommission.builder().orgCode(String.valueOf(customerId)).slabStart(orgServiceChargeDTO.getStartRange())
				.slabEnd(orgServiceChargeDTO.getEndRange()).commissionValue(orgServiceChargeDTO.getVodafoneComm())
				.commissionType(orgServiceChargeDTO.getCommisionType())
				.dateTimeOfLastUpdate(DateUtility.getCurrentTimeStamp())
				.commissionSource(
						orgServiceChargeDTO.getCommissionSource() != null ? orgServiceChargeDTO.getCommissionSource()
								: "MERCHANT")
				.commissionValueFlat(orgServiceChargeDTO.getVodafoneCommFlat())
				.merchantCommissionValue(orgServiceChargeDTO.getMerchantCommissionValue())
				.merchantCommissionValueFlat(orgServiceChargeDTO.getMerchantCommissionValueFlat())
				.txnSubType(orgServiceChargeDTO.getTxnSubType())
				.txnType(orgServiceChargeDTO.getTxnType())
				.chargedOn(orgServiceChargeDTO.getChargedOn()==null? ChargedOnType.TRANSACTION_AMOUNT : orgServiceChargeDTO.getChargedOn())
				.build()

		).collect(Collectors.toList());
		masterData.setOrgServiceCharge(updatedServiceCharge);

	}

	private void updateAddressFields(CustomerAddressDTO addressOrg, Address address) {
		address.setCity(StringUtils.defaultIfBlank(addressOrg.getCustomerTown(), address.getCity()));
		address.setHouseNo(StringUtils.defaultIfBlank(addressOrg.getCustomerBuildingName(), address.getHouseNo()));
		address.setPinCode(StringUtils.defaultIfBlank(addressOrg.getCustomerPinCode(), address.getPinCode()));
		address.setTown(StringUtils.defaultIfBlank(addressOrg.getCustomerTown(), address.getCity()));
		address.setZoneNumber(StringUtils.defaultIfBlank(addressOrg.getZoneNumber(), address.getZoneNumber()));
		address.setStreetNumber(StringUtils.defaultIfBlank(addressOrg.getCustomerStreet(), address.getStreetNumber()));
		address.setUnitNumber(StringUtils.defaultIfBlank(addressOrg.getUnitNumber(), address.getUnitNumber()));
		address.setCountry(StringUtils.defaultIfBlank(addressOrg.getCountry(), address.getCountry()));
		address.setBuildingNumber(
				StringUtils.defaultIfBlank(addressOrg.getBuildingNumber(), address.getBuildingNumber()));

	}

	private void updateRfiForSignatories(HttpServletRequest request, List<SignatoryUpdateModel> signatories) {
		for (SignatoryUpdateModel signatoryUpdateModel : signatories) {
			if (signatoryUpdateModel.getAuthSignId() == null
					|| !Boolean.TRUE.equals(signatoryUpdateModel.getIsRfiRequired()))
				continue;
			EnumMap<RFIField, String> map = new EnumMap<>(RFIField.class);
			updateRfiFieldsForSignatory(signatoryUpdateModel, map);
			if (MapUtils.isNotEmpty(map)) {
				log.info("updating rfi for signatory id: {}", signatoryUpdateModel.getAuthSignId());
				rfiService.updateRfi(request, signatoryUpdateModel.getAuthSignId(), map, null);
			}
		}
	}

	private void updateRfiFieldsForSignatory(SignatoryUpdateModel signatoryUpdateModel, Map<RFIField, String> map) {
		if (signatoryUpdateModel.getOtherName() != null) {
			map.put(RFIField.RFI_ADDITIONALNAMES, signatoryUpdateModel.getOtherName());
			map.put(RFIField.RFI_OTHERNAME, signatoryUpdateModel.getOtherName());
		}
		if (signatoryUpdateModel.getCountryOfBirth() != null)
			map.put(RFIField.RFI_COUNTRYOFBIRTH, signatoryUpdateModel.getCountryOfBirth());
		if (signatoryUpdateModel.getCountryOfStudy() != null)
			map.put(RFIField.RFI_COUNTRYOFSTUDY, signatoryUpdateModel.getCountryOfStudy());
		if (signatoryUpdateModel.getCountryOfResidence() != null)
			map.put(RFIField.RFI_COUNTRYOFRESIDENCE, signatoryUpdateModel.getCountryOfResidence());
		if (signatoryUpdateModel.getProfession() != null)
			map.put(RFIField.RFI_PROFESSION, signatoryUpdateModel.getProfession());
		if (signatoryUpdateModel.getCurrentAddress() != null) {
			CustomerAddressDTO address = signatoryUpdateModel.getCurrentAddress();
			if (address.getZoneNumber() != null)
				map.put(RFIField.RFI_ADDR_ZONENUMBER, address.getZoneNumber());
			if (address.getCustomerBuildingName() != null)
				map.put(RFIField.RFI_ADDR_BUILDINGNUMBER, address.getCustomerBuildingName());
			if (address.getCustomerStreet() != null)
				map.put(RFIField.RFI_ADDR_STREETNUMBER, address.getCustomerStreet());
			if (address.getUnitNumber() != null)
				map.put(RFIField.RFI_ADDR_UNITNUMBER, address.getUnitNumber());
		}
	}

	private void updateRfiForOrg(HttpServletRequest request, OrgUpdateDetailDto orgUpdateDetailDto) {
		EnumMap<RFIField, String> map = new EnumMap<>(RFIField.class);
		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		if (updateDetails.getEstDate() != null) {
			map.put(RFIField.RFI_DATEOF_EST,
					DateUtility.getDateFromLong(updateDetails.getEstDate(), DateUtility.DD_MM_YYYY));
		}
		if (updateDetails.getEstRemarks() != null)
			map.put(RFIField.RFI_EST_REMARKS, updateDetails.getEstRemarks());
		if (updateDetails.getOverseasBranch() != null)
			map.put(RFIField.RFI_OVERSEASBRANCH, updateDetails.getOverseasBranch());
		if (updateDetails.getPaDeclaration() != null)
			map.put(RFIField.RFI_PADECLARATION, updateDetails.getPaDeclaration());
		if (updateDetails.getPlaceOfEst() != null)
			map.put(RFIField.RFI_PLACEOF_EST, updateDetails.getPlaceOfEst());

		if (MapUtils.isNotEmpty(map)) {
			log.info("updating rfi since map is not empty, size: {}", map.size());
			rfiService.updateRfi(request, orgUpdateDetailDto.getCustomerId(), map, ActionType.ORGANIZATIONONBOARD);
		}
	}

	private void createSignatoryModel(SignatoryUpdateModel signatory, MerchantCoreMasterData masterData,
			Long customerId, SignatoryUserType userType) {

		Agent agent = validateAgent(signatory.getAuthSignId(), userType);
		if (agent == null) {
			log.info("No Such {}  for id : {}", userType.name(), signatory.getAuthSignId());
			return;
		}
		SignatoryModel signatoryModel = SignatoryModel.builder().build();
		BeanUtils.copyProperties(agent, signatoryModel);

		signatoryModel.setId(signatory.getAuthSignId());
		signatoryModel.setOrganizationId(String.valueOf(customerId));
		signatoryModel.setUserType(userType);

		NonNullBeanUtil.copyProperties(signatory, signatoryModel);
		if (!CollectionUtils.isEmpty(signatory.getSignatoryImageIds()))
			signatoryModel.setImageIds(signatory.getSignatoryImageIds());

		if (signatory.getCurrentAddress() != null) {
			signatoryModel.addAddress(
					updateSignatoryAddress(customerId, signatory.getAuthSignId(), signatory.getCurrentAddress(),
							AddressTypeEnum.SECONDARY, AddressUserType.valueOf(userType.name())));
		}
		if (signatory.getPermanentAddress() != null) {
			signatoryModel.addAddress(
					updateSignatoryAddress(customerId, signatory.getAuthSignId(), signatory.getPermanentAddress(),
							AddressTypeEnum.PRIMARY, AddressUserType.valueOf(userType.name())));
		}

		if (signatory.getIdDetails() != null) {
			signatoryModel.setIdType(signatory.getIdDetails().getIdType());
			signatoryModel.setIdNumber(signatory.getIdDetails().getIdNumber());
			signatoryModel.setVisaNumber(
					StringUtils.defaultIfBlank(signatory.getIdDetails().getVisaNumber(), agent.getVisaNumber()));
			if (signatory.getIdDetails().getVisaExpiry() != null
					&& DateUtility.isLongDateValid(signatory.getIdDetails().getVisaExpiry()))
				signatoryModel
						.setVisaExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getVisaExpiry()));
			if (DateUtility.isLongDateValid(signatory.getIdDetails().getIdExpiry()))
				signatoryModel.setIdExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getIdExpiry()));

		}

		if (signatory.getDob() != null && DateUtility.isLongDateValid(signatory.getDob()))
			signatoryModel.setDob(DateUtility.getTimestampFromLong(signatory.getDob()));

		masterData.addSignatory(signatoryModel);

	}

	private Address updateSignatoryAddress(Long customerId, Long signatoryId, CustomerAddressDTO addressDTO,
			AddressTypeEnum addressType, AddressUserType userType) {

		Address address = validateAddress(signatoryId, addressType, userType, customerId);

		address.setCity(addressDTO.getCustomerTown());
		address.setHouseNo(addressDTO.getCustomerBuildingName());
		address.setPinCode(addressDTO.getCustomerPinCode());
		address.setTown(addressDTO.getCustomerTown());
		address.setZoneNumber(addressDTO.getZoneNumber());
		address.setStreetNumber(addressDTO.getCustomerStreet());
		address.setUnitNumber(addressDTO.getUnitNumber());
		address.setCountry(addressDTO.getCountry());
		address.setBuildingNumber(addressDTO.getBuildingNumber());
		address.setUserType(userType);
		address.setAddressType(addressType);
		address.setCustomerId(customerId);
		return address;
	}

	private void updateCustomerProfile(OrgUpdateDetailDto orgUpdateDetailDto, MerchantCoreMasterData masterData) {

		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		CustomerProfile profile = orgUpdateDetailDto.getCustomerProfile();
		if (updateDetails != null) {
			profile.setFirstName(StringUtils.defaultIfBlank(updateDetails.getOrgName(), profile.getFirstName()));
			if (StringUtils.isNotBlank(updateDetails.getAgentCode()))
				profile.setAgentCode(updateDetails.getAgentCode());
			if (StringUtils.isNotBlank(updateDetails.getLongitude()))
				profile.setLongitude(updateDetails.getLongitude());
			if (StringUtils.isNotBlank(updateDetails.getLatitude()))
				profile.setLatitude(updateDetails.getLatitude());
			if (StringUtils.isNotBlank(updateDetails.getAppLanguage()))
				profile.setAppLanguage(updateDetails.getAppLanguage());
			if (updateDetails.getIsTxnEmailNotificationEnabled() != null)
				profile.setIsTxnEmailNotificationEnabled(updateDetails.getIsTxnEmailNotificationEnabled());
			if (updateDetails.getIsNotificationEnabled() != null)
				profile.setIsNotificationEnabled(updateDetails.getIsNotificationEnabled());
			if (updateDetails.getLandline() != null)
				profile.setMobile(updateDetails.getLandline());
			profile.setIsBiometricPopUp(
					ObjectUtils.defaultIfNull(updateDetails.getIsBiometricPopUp(), profile.getIsBiometricPopUp()));
			if (orgUpdateDetailDto.getAddressOfHq() != null) {
				profile.setLongitude(StringUtils.defaultIfBlank(orgUpdateDetailDto.getAddressOfHq().getLongitude()
						, profile.getLongitude()));
				profile.setLatitude(StringUtils.defaultIfBlank(orgUpdateDetailDto.getAddressOfHq().getLatitude()
						, profile.getLatitude()));
			}

			masterData.setCustomerProfile(profile);
		}
	}

	private OrgUpdateDetailDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateDetailDto) orgUpdateDto;
	}
	
	private boolean updateAdminAgent(MerchantCoreMasterData masterData, OrganizationDetails orgDetails,String email) {
		AgentDetail agent = agentDetailRepository.findFirstByOrganisationIdAndEmailId(orgDetails.getOrgId(), email);
		if(agent==null) {
			log.info("invalid email: {}", email);
		}
		else if(Boolean.FALSE.equals(agent.getIsAdmin())){
			agent.setIsAdmin(Boolean.TRUE);
			masterData.setAgentDetail(agent);
			orgDetails.setAgentMobileNumber(agent.getMobile());
			return true;
		}
		return false;

	}

	private Agent validateAgent(Long authSignId, SignatoryUserType userType) {

		if (authSignId == null) {
			return Agent.builder().build();
		}
		return agentRepository.findById(authSignId);

	}

	private Address validateAddress(Long signatoryId, AddressTypeEnum addressType, AddressUserType userType,
			Long customerId) {
		Address address = (signatoryId != null)
				? addressRepository.findFirstByAgentIdAndUserTypeAndAddressType(signatoryId, addressType, userType)
				: null;

		if (address == null) {
			address = Address.builder().customerId(customerId).addressType(addressType).signatoryId(signatoryId)
					.userType(userType).build();
		}

		return address;
	}

	private void amlCallForSignatoryShareHolderAddition(ResponseDTO response, HttpServletRequest request, boolean callShareholderAmlCheck, Long customerId) {
		if (callShareholderAmlCheck && (response!=null && response.getStatusCode()>= ResponseCodeConstant.SUCCESS_CODE)) {
			Long requestId = Utility.getRequestId(request);
			log.info("AML call for added shareholders for organization : {}",customerId);
			amlCallService.sendStatusChangeAmlNotification(request, requestId, customerId, ApplicationConstants.SIGNATORY_SHAREHOLDER_ADDITION);
		}

	}
}
