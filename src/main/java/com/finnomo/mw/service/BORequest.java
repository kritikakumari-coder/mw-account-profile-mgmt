package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Slf4j
public abstract class BORequest {

	@Autowired
	protected CustomerProfileRepository customerProfileRepository;

	@Autowired
	protected OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	protected CustomerKycRepository customerKycRepository;

	@Autowired
	protected ObjectMapper objectMapper;

	@Autowired
	protected ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	protected ImageRepository imageRepository;

	@Autowired
	protected EventLockService eventLockService;

	protected void validateCustomerProfile(OrgUpdateDto orgUpdateDto, UserType userType) {
		validateId(orgUpdateDto.getCustomerId());

		CustomerProfile orgProfile = customerProfileRepository.findByCustomerIdAndUserType(orgUpdateDto.getCustomerId(),
				userType);
		if (orgProfile == null || Boolean.FALSE.equals(orgProfile.getIsEnabled())) {
			log.info("invalid profile for customerId: {}", orgUpdateDto.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);
		}

		orgUpdateDto.setCustomerProfile(orgProfile);
	}

	protected OrganizationDetails validateOrganizationDetails(Long customerId) {
		validateId(customerId);
		OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(customerId);
		if (orgDetails == null) {
			log.info("Org Details not present for : {}", customerId);
			throw new ValidationException(ResponseCodeConstant.INVALID_ORGANIZATION_CODE);
		}
		return orgDetails;
	}

	protected void validateId(Long id) {
		if (id == null || id == 0) {
			log.info("id is null ");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

	public abstract void validateBoRequest(HttpServletRequest request, OrgUpdateDto orgUpdateDto);

	public abstract ResponseDTO performAction(HttpServletRequest request, OrgUpdateDto orgUpdateDto);

}
