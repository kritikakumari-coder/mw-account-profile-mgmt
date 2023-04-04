package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.OrgBankUpdateDTO;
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
	public void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgBankUpdateDTO orgBankUpdateDTO = getDTO(agentActionDto);
		if (orgBankUpdateDTO.getUpdateBank() == null) {
			log.info("bank fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(agentActionDto, UserType.ORGANIZATION);
		orgBankUpdateDTO.setOrgDetails(validateOrganizationDetails(agentActionDto.getCustomerId()));
		validateBank(orgBankUpdateDTO);
	}

	private void validateBank(OrgBankUpdateDTO orgBankUpdateDTO) {
		CustomerProfile profile = orgBankUpdateDTO.getCustomerProfile();
		if (!UserSubType.UTILITY_MERCHANT.equals(profile.getUserSubType()))
			orgBankUpdateDTO.getUpdateBank().setOrganizationSubAccountType(OrganizationSubAccountType.GENERAL);
		else if (orgBankUpdateDTO.getUpdateBank().getOrganizationSubAccountType() == null) {
			log.info("invalid account Type");
			throw new ValidationException(ResponseCodeConstant.INVALID_ORG_SUB_ACC_TYPE);
		}

		OrganisationBeneficiaryBank orgBank = organisationBankRepository
				.findFirstByOrganisationCodeAndIsActiveAndOrganisationSubAccountType(orgBankUpdateDTO.getCustomerId(),
						true, orgBankUpdateDTO.getUpdateBank().getOrganizationSubAccountType());
		if (orgBank == null) {
			log.info(" no bank account available for customerId: {}", orgBankUpdateDTO.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		orgBankUpdateDTO.setOrgBank(orgBank);
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgBankUpdateDTO orgBankUpdateDTO = getDTO(agentActionDto);
		OrganisationBeneficiaryBank orgBank = orgBankUpdateDTO.getOrgBank();
		NonNullBeanUtil.copyProperties(orgBankUpdateDTO.getUpdateBank(), orgBank);
		organisationBankRepository.save(orgBank);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	@Override
	public boolean isTicketMandatory() {
		return false;
	}

	@Override
	public ResponseDTO initiateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {

		return null;
	}

	private OrgBankUpdateDTO getDTO(AgentActionDto agentActionDto) {
		return (OrgBankUpdateDTO) agentActionDto;
	}

}
