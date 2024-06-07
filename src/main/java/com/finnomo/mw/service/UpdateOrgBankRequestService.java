package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrgUpdateBankDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.OrganisationBeneficiaryBank.OrganizationSubAccountType;
import com.finnomo.mw.repo.AgentDetailRepository;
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

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Value("${call.center.help.details}")
	private String customerCareHelp;

	@Autowired
	private Producer producer;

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
		orgBank.setIsAccountVerified(Boolean.FALSE);
		organisationBankRepository.save(orgBank);

		AgentDetail adminAgent = getAgentDetail(orgUpdateDto.getOrgDetails());
		if (adminAgent != null) {
			Map<String, Object> map = new HashMap<>();
			map.put(EngagementConstants.FIRST_NAME, orgUpdateBankDto.getCustomerProfile().getFirstName());
			map.put(EngagementConstants.TICKET_ID, orgUpdateBankDto.getSaveTicketResponse() == null ? ""
					: orgUpdateBankDto.getSaveTicketResponse().getTicketId());
			map.put(EngagementConstants.CC_DETAILS, customerCareHelp);
			QueueDTO queueDTO = QueueDTO.builder().additionalFields(map)
					.codeConstant(EngagementConstants.UPDATE_BANK_SUCCESS).agentId(adminAgent.getAgentDetailId())
					.build();
			producer.sendEmailAndSmsToTopic(queueDTO);
		}

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private OrgUpdateBankDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateBankDto) orgUpdateDto;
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
