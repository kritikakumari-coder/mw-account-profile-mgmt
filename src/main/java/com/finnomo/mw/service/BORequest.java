package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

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

	protected void validateCustomerProfile(AgentActionDto agentActionDto, UserType userType) {
		validateId(agentActionDto.getCustomerId());

		CustomerProfile orgProfile = customerProfileRepository
				.findByCustomerIdAndUserType(agentActionDto.getCustomerId(), userType);
		if (orgProfile == null || Boolean.FALSE.equals(orgProfile.getIsEnabled())) {
			log.info("invalid profile for customerId: {}", agentActionDto.getCustomerId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		agentActionDto.setCustomerProfile(orgProfile);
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

	protected CustomerKyc validateCustomerKyc(Long customerId) {
		validateId(customerId);
		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(customerId, true);
		if (customerKyc == null) {
			log.info("Kyc details not present for : {}", customerId);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		return customerKyc;
	}

	protected void validateImage(Long imageId) {
		validateId(imageId);
		ImageDTO image = imageRepository.findByImageId(imageId);
		if (image == null) {
			log.info("image not present for : {}", imageId);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
	}

	protected void validateId(Long id) {
		if (id == null || id == 0) {
			log.info("id is null ");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

	protected TicketDetailsModel getTicketDetailsModel(Long ticketId) {
//		TicketService Call
		return TicketDetailsModel.builder().ticketNumber(ticketId).build();
	}

	public AgentActionDto buildRequest(AgentActionDto agentActionDto) {

		if (agentActionDto.getTicketId() == null)
			return agentActionDto;

		TicketDetailsModel ticketDetails = getTicketDetailsModel(agentActionDto.getTicketId());
		if (ticketDetails == null) {
			log.info("No Ticket found for id: {}", agentActionDto.getTicketId());
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		agentActionDto.setTicketDetailsModel(ticketDetails);

		AgentActionDto agentActionDto2 = Utility.getObjectFromTicketData(ticketDetails.getTicketData(),
				agentActionDto.getClass());
		NonNullBeanUtil.copyProperties(agentActionDto, agentActionDto2);
//		fetch Ticket Details from DB and get ticketData:
//		Build orgDetailUpdateDTO from ticketData String with objectMapper

		return agentActionDto2;

	}

	public abstract boolean isTicketMandatory();

	public abstract void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto);

//	check for any pending ticket for customer and requestType and createTicket
//	Long ticketNumber = 1234l;
//	agentActionDto.setTicketId(ticketNumber);
//	ticketDetailsModel = TicketDetailsModel.builder().ticketNumber(ticketNumber)
//			.customerId(agentActionDto.getCustomerId())
//			.ticketCategory(agentActionDto.getRequestType().name()).ticketStatus(TicketStatus.PENDING)
//			.ticketData(Utility.createTicketData(agentActionDto)).build();
//	log.info(ticketDetailsModel.getTicketData());

//	Tasks of this method:
//	1: check any pending ticket: if present then return error response
//	2: create ticket 
//	3: create TicketDetailsModel
	public abstract ResponseDTO initiateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto);

	public abstract ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto);

}
