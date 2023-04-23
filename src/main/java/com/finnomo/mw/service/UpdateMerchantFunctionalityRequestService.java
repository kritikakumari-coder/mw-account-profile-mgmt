package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.MerchantFunctionalityDTO;
import com.finnomo.mw.dto.OrgFunctionalityUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.util.NonNullBeanUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class UpdateMerchantFunctionalityRequestService extends BORequest {

	@Autowired
	private RolesAccessMappingRepository rolesAccessMappingRepository;

	@Override
	public void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgFunctionalityUpdateDTO orgFunctionalityUpdateDTO = getDTO(agentActionDto);
		if (orgFunctionalityUpdateDTO.getFunctionality() == null) {
			log.info("functionality fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(agentActionDto, UserType.ORGANIZATION);
		orgFunctionalityUpdateDTO.setOrgDetails(validateOrganizationDetails(orgFunctionalityUpdateDTO.getCustomerId()));
		RolesAccessMapping rolesAccessMapping = rolesAccessMappingRepository
				.findByOrganizationCodeAndTicketStatus(orgFunctionalityUpdateDTO.getCustomerId(), TicketStatus.PENDING);
		if (rolesAccessMapping == null) {
			log.info("Roles Access Mapping not present for : {}", orgFunctionalityUpdateDTO.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		orgFunctionalityUpdateDTO.setRolesAccessMapping(rolesAccessMapping);
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgFunctionalityUpdateDTO orgFunctionalityUpdateDTO = getDTO(agentActionDto);
		MerchantFunctionalityDTO functionality = orgFunctionalityUpdateDTO.getFunctionality();
		RolesAccessMapping rolesAccessMapping = orgFunctionalityUpdateDTO.getRolesAccessMapping();
		NonNullBeanUtil.copyProperties(functionality, rolesAccessMapping);
		rolesAccessMappingRepository.save(rolesAccessMapping);

		if (functionality.getDigitalCapabilities() != null) {
			OrganizationDetails orgDetails = orgFunctionalityUpdateDTO.getOrgDetails();
			orgDetails.setDigitalCapabilities(functionality.getDigitalCapabilities());
			organizationDetailsRepository.save(orgDetails);
		}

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

	private OrgFunctionalityUpdateDTO getDTO(AgentActionDto agentActionDto) {
		return (OrgFunctionalityUpdateDTO) agentActionDto;
	}

}
