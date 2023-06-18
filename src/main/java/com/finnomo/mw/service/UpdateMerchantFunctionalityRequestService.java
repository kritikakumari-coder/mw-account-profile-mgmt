package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.MerchantFunctionalityDTO;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.OrgUpdateFunctionalityDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class UpdateMerchantFunctionalityRequestService extends BORequest {

	@Autowired
	private RolesAccessMappingRepository rolesAccessMappingRepository;
	
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;

	@Override
	public void validateBoRequest(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateFunctionalityDto orgUpdateFunctionalityDto = getDTO(orgUpdateDto);
		if (orgUpdateFunctionalityDto.getFunctionality() == null) {
			log.info("functionality fields are null");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		validateCustomerProfile(orgUpdateDto, UserType.ORGANIZATION);
		orgUpdateFunctionalityDto.setOrgDetails(validateOrganizationDetails(orgUpdateFunctionalityDto.getCustomerId()));
		RolesAccessMapping rolesAccessMapping = rolesAccessMappingRepository
				.findByOrganizationCodeAndIsActive(orgUpdateFunctionalityDto.getCustomerId(), true);
		orgUpdateFunctionalityDto.setRolesAccessMapping(rolesAccessMapping);
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, OrgUpdateDto orgUpdateDto) {

		OrgUpdateFunctionalityDto orgUpdateFunctionalityDto = getDTO(orgUpdateDto);
		MerchantFunctionalityDTO functionality = orgUpdateFunctionalityDto.getFunctionality();
		RolesAccessMapping rolesAccessMapping = orgUpdateFunctionalityDto.getRolesAccessMapping();
		if (rolesAccessMapping == null) {
			rolesAccessMapping = RolesAccessMapping.builder()
					.organizationCode(orgUpdateFunctionalityDto.getCustomerId()).isActive(true).isAllowed(true)
					.isAppLoginEnabled(true).channel(Utility.getChannel(request))
					.userType(orgUpdateFunctionalityDto.getCustomerProfile().getUserType())
					.orgSubType(Utility.valueOf(orgUpdateFunctionalityDto.getCustomerProfile().getUserSubType()))
					.build();
			log.info("roles access mapping not found for customerId: {}", orgUpdateFunctionalityDto.getCustomerId());
		}

		NonNullBeanUtil.copyProperties(functionality, rolesAccessMapping);
		rolesAccessMappingRepository.save(rolesAccessMapping);
		if(functionality.getDigitalCapabilities()!=null) {
			Map<String, Object> map = new HashMap<>();
			map.put("digitalCapabilities", functionality.getDigitalCapabilities());
			organizationDetailsRepo.update(orgUpdateDto.getOrgDetails(),map);
		}
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private OrgUpdateFunctionalityDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateFunctionalityDto) orgUpdateDto;
	}

}
