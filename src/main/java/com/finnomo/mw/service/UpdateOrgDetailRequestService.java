package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.OrgDetailUpdateDTO;
import com.finnomo.mw.dto.OrgUpdateRequestDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class UpdateOrgDetailRequestService extends BORequest {

	@Autowired
	private AddressRepository addressRepository;

	@Override
	public void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgDetailUpdateDTO orgDetailUpdateDTO = getDTO(agentActionDto);
		if (Utility.isAllNull(orgDetailUpdateDTO.getUpdateDetails(), orgDetailUpdateDTO.getAddressOfEst(),
				orgDetailUpdateDTO.getAddressOfHq())) {
			log.info("all fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(agentActionDto, UserType.ORGANIZATION);
		orgDetailUpdateDTO.setOrgDetails(validateOrganizationDetails(agentActionDto.getCustomerId()));
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto) {

		OrgDetailUpdateDTO orgDetailUpdateDTO = getDTO(agentActionDto);
		OrgUpdateRequestDto updateDetails = orgDetailUpdateDTO.getUpdateDetails();
		OrganizationDetails orgDetails = orgDetailUpdateDTO.getOrgDetails();

		if (updateDetails != null)
			NonNullBeanUtil.copyProperties(updateDetails, orgDetails);

		if (orgDetailUpdateDTO.getAddressOfEst() != null) {
			Address address = addressRepository.findByCustomerIdAndAddressType(orgDetailUpdateDTO.getCustomerId(),
					AddressTypeEnum.PRIMARY);
			NonNullBeanUtil.copyProperties(orgDetailUpdateDTO.getAddressOfEst(), address);
			if (address != null) {
				NonNullBeanUtil.copyProperties(orgDetailUpdateDTO.getAddressOfEst(), address);
				addressRepository.save(address);
			}
		}

		if (orgDetailUpdateDTO.getAddressOfHq() != null) {
			Address address = addressRepository.findByCustomerIdAndAddressType(orgDetailUpdateDTO.getCustomerId(),
					AddressTypeEnum.SECONDARY);
			if (address != null) {
				NonNullBeanUtil.copyProperties(orgDetailUpdateDTO.getAddressOfEst(), address);
				addressRepository.save(address);
			}
		}

		CustomerProfile profile = orgDetailUpdateDTO.getCustomerProfile();
		if (updateDetails != null && StringUtils.isNotBlank(updateDetails.getOrgName()))
			profile.setFirstName(updateDetails.getOrgName());
		if (updateDetails != null && StringUtils.isNotBlank(updateDetails.getAgentCode()))
			profile.setAgentCode(updateDetails.getAgentCode());

		customerProfileRepository.save(profile);
		organizationDetailsRepository.save(orgDetails);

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

	private OrgDetailUpdateDTO getDTO(AgentActionDto agentActionDto) {
		return (OrgDetailUpdateDTO) agentActionDto;
	}
}
