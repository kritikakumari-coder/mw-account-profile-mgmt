package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrgUpdateBankDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganisationBeneficiaryBank.OrganizationSubAccountType;
import com.finnomo.mw.repo.OrganisationBankRepository;
import com.finnomo.mw.util.NonNullBeanUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class UpdateOrgBankRequestService extends BORequest {

	@Autowired
	private OrganisationBankRepository organisationBankRepository;

	@Override
	public void validateBoRequest(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateBankDto orgUpdateBankDto = getDTO(orgUpdateDto);
		if (orgUpdateBankDto.getUpdateBank() == null) {
			log.info("bank fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(orgUpdateDto, UserType.ORGANIZATION);
		orgUpdateBankDto.setOrgDetails(validateOrganizationDetails(orgUpdateDto.getCustomerId()));
		validateBank(orgUpdateBankDto);
		if (CollectionUtils.isNotEmpty(orgUpdateBankDto.getImageIds())) {
			log.info("validating images");
			imageService.validateImages(orgUpdateBankDto.getImageIds());
		}
	}

	private void validateBank(OrgUpdateBankDto orgUpdateBankDto) {
		CustomerProfile profile = orgUpdateBankDto.getCustomerProfile();
		if (!UserSubType.UTILITY_MERCHANT.equals(profile.getUserSubType()))
			orgUpdateBankDto.getUpdateBank().setOrganizationSubAccountType(OrganizationSubAccountType.GENERAL);
		else if (orgUpdateBankDto.getUpdateBank().getOrganizationSubAccountType() == null) {
			log.info("invalid account Type");
			throw new ValidationException(ResponseCodeConstant.INVALID_ORG_SUB_ACC_TYPE);
		}

		OrganisationBeneficiaryBank orgBank = organisationBankRepository
				.findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(orgUpdateBankDto.getCustomerId(),
						true, orgUpdateBankDto.getUpdateBank().getOrganizationSubAccountType());
		if (orgBank == null) {
			log.info(" no bank account available for customerId: {}", orgUpdateBankDto.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		orgUpdateBankDto.setOrgBank(orgBank);
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateBankDto orgUpdateBankDto = getDTO(orgUpdateDto);
		OrganisationBeneficiaryBank orgBank = orgUpdateBankDto.getOrgBank();
		NonNullBeanUtil.copyProperties(orgUpdateBankDto.getUpdateBank(), orgBank);

		if (CollectionUtils.isNotEmpty(orgUpdateBankDto.getImageIds())) {
			log.info("mapping imageIds");
			imageService.saveCustomerImages(orgUpdateBankDto.getCustomerId(), orgUpdateBankDto.getImageIds());
		}

		organisationBankRepository.save(orgBank);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private OrgUpdateBankDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateBankDto) orgUpdateDto;
	}

}
