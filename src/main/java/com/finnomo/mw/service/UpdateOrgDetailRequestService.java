package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.MerchantCoreMasterData;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.OrgUpdateRequestDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SignatoryModel;
import com.finnomo.mw.dto.SignatoryModel.SignatoryUserType;
import com.finnomo.mw.dto.SignatoryUpdateModel;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AddressRepository;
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

	@Override
	public void validateBoRequest(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateDetailDto orgUpdateDetailDto = getDTO(orgUpdateDto);
		if (Utility.isAllNull(orgUpdateDetailDto.getUpdateDetails(), orgUpdateDetailDto.getAddressOfEst(),
				orgUpdateDetailDto.getAddressOfHq(), orgUpdateDetailDto.getSignatories(),
				orgUpdateDetailDto.getPowerOfAttorney())) {
			log.info("all fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(orgUpdateDto, UserType.ORGANIZATION);
		orgUpdateDetailDto.setOrgDetails(validateOrganizationDetails(orgUpdateDto.getCustomerId()));
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateDetailDto orgUpdateDetailDto = getDTO(orgUpdateDto);
		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		OrganizationDetails orgDetails = orgUpdateDetailDto.getOrgDetails();
		List<SignatoryUpdateModel> signatories = orgUpdateDetailDto.getSignatories();
		SignatoryUpdateModel powerOfAttorney = orgUpdateDetailDto.getPowerOfAttorney();
		MerchantCoreMasterData masterData = MerchantCoreMasterData.builder().build();

		if (updateDetails != null) {
			log.info("updating org Details");
			NonNullBeanUtil.copyProperties(updateDetails, orgDetails);
			masterData.setOrganizationDetails(orgDetails);
		}

		if (orgUpdateDetailDto.getAddressOfEst() != null) {
			Address address = addressRepository.findByCustomerIdAndAddressType(orgUpdateDetailDto.getCustomerId(),
					AddressTypeEnum.PRIMARY);
			if (address != null) {
				log.info("updating primary address");
				NonNullBeanUtil.copyProperties(orgUpdateDetailDto.getAddressOfEst(), address);
				masterData.addOrgAddress(address);
			}
		}

		if (orgUpdateDetailDto.getAddressOfHq() != null) {
			Address address = addressRepository.findByCustomerIdAndAddressType(orgUpdateDetailDto.getCustomerId(),
					AddressTypeEnum.SECONDARY);
			if (address != null) {
				log.info("updating secondary address");
				NonNullBeanUtil.copyProperties(orgUpdateDetailDto.getAddressOfEst(), address);
				masterData.addOrgAddress(address);
			}
		}
		if (!CollectionUtils.isEmpty(signatories)) {
			log.info("updating signatory");
			for (SignatoryUpdateModel signatory : signatories) {
				createSignatoryModel(signatory, masterData, orgUpdateDetailDto.getCustomerId(),
						SignatoryUserType.SIGNATORY);
			}
		}

		if (powerOfAttorney != null) {
			log.info("updating POWER_OF_ATTORNEY");
			createSignatoryModel(powerOfAttorney, masterData, orgUpdateDetailDto.getCustomerId(),
					SignatoryUserType.POWER_OF_ATTORNEY);
		}
		updateCustomerProfile(orgUpdateDetailDto, masterData);

		webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private void createSignatoryModel(SignatoryUpdateModel signatory, MerchantCoreMasterData masterData,
			Long customerId, SignatoryUserType userType) {
		SignatoryModel signatoryModel = SignatoryModel.builder().organizationId(String.valueOf(customerId))
				.attachment(signatory.getAttachment()).idNumber(signatory.getIdDetails().getIdNumber())
				.visaNumber(signatory.getIdDetails().getVisaNumber()).idType(signatory.getIdDetails().getIdType())
				.name(signatory.getName()).nationality(signatory.getNationality()).userType(userType)
				.id(signatory.getAuthSignId()).build();
		if (!CollectionUtils.isEmpty(signatory.getSignatoryImageIds()))
			signatoryModel.setImageIds(signatory.getSignatoryImageIds());
		signatoryModel.setVisaExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getVisaExpiry()));
		signatoryModel.setDob(DateUtility.getTimestampFromLong(signatory.getDob()));
		signatoryModel.setIdExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getIdExpiry()));

		if (signatory.getCurrentAddress() != null) {
			signatoryModel.addAddress(updateSignatoryAddress(customerId, signatory.getCurrentAddress(),
					AddressTypeEnum.SECONDARY, AddressUserType.valueOf(userType.name())));
		}
		if (signatory.getPermanentAddress() != null) {
			signatoryModel.addAddress(updateSignatoryAddress(customerId, signatory.getCurrentAddress(),
					AddressTypeEnum.PRIMARY, AddressUserType.valueOf(userType.name())));
		}
		if (signatory.getIdDetails().getVisaExpiry() != null
				&& DateUtility.isLongDateValid(signatory.getIdDetails().getVisaExpiry()))
			signatoryModel.setVisaExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getVisaExpiry()));
		if (signatory.getDob() != null && DateUtility.isLongDateValid(signatory.getDob()))
			signatoryModel.setDob(DateUtility.getTimestampFromLong(signatory.getDob()));
		if (signatory.getIdDetails().getIdExpiry() != null
				&& DateUtility.isLongDateValid(signatory.getIdDetails().getIdExpiry()))
			signatoryModel.setIdExpiry(DateUtility.getTimestampFromLong(signatory.getIdDetails().getIdExpiry()));

	}

	private Address updateSignatoryAddress(Long customerId, CustomerAddressDTO addressDTO, AddressTypeEnum addressType,
			AddressUserType userType) {
		Address address = addressRepository.findFirstByCustomerIdAndCustomerAddressTypeAndUserType(customerId,
				addressType, userType);
		if (address == null)
			address = Address.builder().customerId(customerId).addressType(addressType).userType(userType).build();
		NonNullBeanUtil.copyProperties(addressDTO, address);
		return address;
	}

	private void updateCustomerProfile(OrgUpdateDetailDto orgUpdateDetailDto, MerchantCoreMasterData masterData) {

		OrgUpdateRequestDto updateDetails = orgUpdateDetailDto.getUpdateDetails();
		CustomerProfile profile = orgUpdateDetailDto.getCustomerProfile();
		if (updateDetails != null) {
			if (StringUtils.isNotBlank(updateDetails.getOrgName()))
				profile.setFirstName(updateDetails.getOrgName());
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
			masterData.setCustomerProfile(profile);
		}
	}

	private OrgUpdateDetailDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateDetailDto) orgUpdateDto;
	}
}
