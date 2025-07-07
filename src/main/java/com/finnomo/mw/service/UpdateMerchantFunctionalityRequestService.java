package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.MerchantFunctionalityDTO;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.OrgUpdateFunctionalityDto;
import com.finnomo.mw.dto.QueueDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.util.NonNullBeanUtil;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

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
	
	@Autowired
	private AgentDetailRepository agentDetailRepo;
	
	@Autowired
	private Producer producer;
	
	
	@Value("${brand.name}")
	private String brandName;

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
			Long ticketId = ObjectUtils.isEmpty(orgUpdateDto.getSaveTicketResponse())?null : orgUpdateDto.getSaveTicketResponse().getTicketId();
			log.debug("DEBUG : ticketID : {}",ticketId);
			rolesAccessMapping = RolesAccessMapping.builder()
					.organizationCode(orgUpdateFunctionalityDto.getCustomerId()).isActive(true).isAllowed(true)
					.isAppLoginEnabled(true).channel(Utility.getChannel(request))
					.userType(orgUpdateFunctionalityDto.getCustomerProfile().getUserType())
					.orgSubType(Utility.valueOf(orgUpdateFunctionalityDto.getCustomerProfile().getUserSubType()))
					.ticketId(ticketId).ticketStatus(TicketStatus.APPROVED)
					.build();
			log.info("roles access mapping not found for customerId: {}", orgUpdateFunctionalityDto.getCustomerId());
		}
		if (functionality.getCashInPOS() == null)
			functionality.setCashInPOS(Boolean.FALSE);
		if (functionality.getCustomerPaymentPOS() == null)
			functionality.setCustomerPaymentPOS(Boolean.FALSE);
		NonNullBeanUtil.copyProperties(functionality, rolesAccessMapping);
		
		log.info("functionality:{},rolesAccessMapping:{}",functionality,rolesAccessMapping);
		if (orgUpdateFunctionalityDto.getFunctionality() != null
				&& orgUpdateFunctionalityDto.getFunctionality().getFundTransferApiCapabilities() != null) {
			log.info("Fund Transfer API Capabilities for Roles AccessMapping for org ID: {}",
					orgUpdateFunctionalityDto.getCustomerId());
			rolesAccessMapping.setFundTransferCapabilitiesAPI(orgUpdateFunctionalityDto
					.getFunctionality().getFundTransferApiCapabilities());
		}
		if (orgUpdateFunctionalityDto.getFunctionality() != null
				&& orgUpdateFunctionalityDto.getFunctionality().getFundTransferBoCapabilities() != null) {
			log.info("Fund Transfer BO Capabilities for Roles AccessMapping for org ID: {}",
					orgUpdateFunctionalityDto.getCustomerId());
			rolesAccessMapping.setFundTransferCapabilitiesBO(orgUpdateFunctionalityDto
					.getFunctionality().getFundTransferBoCapabilities());
		}
		if (orgUpdateFunctionalityDto.getFunctionality() != null
				&& orgUpdateFunctionalityDto.getFunctionality().getInternationalRemittance() != null) {
			log.info("InternationalRemittance BO Capabilities for Roles AccessMapping for org ID: {}",
					orgUpdateFunctionalityDto.getCustomerId());
			rolesAccessMapping.setInternationalRemittance(orgUpdateFunctionalityDto
					.getFunctionality().getInternationalRemittance());
		}
		rolesAccessMappingRepository.save(rolesAccessMapping);
		if(functionality.getDigitalCapabilities()!=null) {
			Map<String, Object> map = new HashMap<>();
			map.put("digitalCapabilities", functionality.getDigitalCapabilities());
			organizationDetailsRepo.update(orgUpdateDto.getOrgDetails(),map);
		}
		CustomerProfile orgProfile = customerProfileRepository.findByCustomerIdAndUserType(orgUpdateDto.getCustomerId(),
				UserType.ORGANIZATION);
		AgentDetail agentDetail = agentDetailRepo.findAdminAgent(orgProfile.getCustomerId());
		String email = agentDetail.getEmail() == null ? orgProfile.getEmail() : agentDetail.getEmail();
		log.info("Sending email to agent id : {} and email id : {}",agentDetail.getAgentDetailId(),email);
		sendSuccessCommForUpdateFunctionality(Utility.getRequestId(request), functionality, orgProfile, "approved", email);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private void sendSuccessCommForUpdateFunctionality(Long requestId,
			MerchantFunctionalityDTO currentConfig, CustomerProfile customerProfile, String ticketAction, String email) {

		try {
		log.info(ApplicationConstants.LOG_PREFIX + "sendSuccessCommForUpdateFunctionality started", requestId);

		Map<String, Object> payerMap = new HashMap<>();
		payerMap.put(EngagementConstants.ORGANIZATION_NAME, customerProfile.getFirstName());
		payerMap.put(EngagementConstants.MOBILE, customerProfile.getMobile());
		payerMap.put(EngagementConstants.BRAND_NAME, brandName);
		payerMap.put(EngagementConstants.CASH_IN, getFunctionalityStatus(String.valueOf(currentConfig.getCashIn())));
		payerMap.put(EngagementConstants.CASH_OUT, getFunctionalityStatus(String.valueOf(currentConfig.getCashOut())));
		payerMap.put(EngagementConstants.ORG_REG,
				getFunctionalityStatus(String.valueOf(currentConfig.getOrganizationRegistration())));
		payerMap.put(EngagementConstants.CUST_REG,
				getFunctionalityStatus(String.valueOf(currentConfig.getCustomerRegistration())));
		payerMap.put(EngagementConstants.ACTION, ticketAction);
		QueueDTO notification = QueueDTO.builder().email(email)
				.lang(customerProfile.getAppLanguage() != null ? customerProfile.getAppLanguage() : "en")
				.notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap)
				.codeConstant(EngagementConstants.ORG_ACCESS_FUNCTIONALITY_STATUS_UPDATE).build();
		producer.sendEmailAndSmsToTopic(notification);
		notification.setNotificationChannel(NotificationChannels.MESSAGE);
		log.info("Notification queued in kafka");
		}
		catch(Exception e) {
			log.error("Error while putting notification in kafka : {}",e.getMessage());
		}
	}
	
	private String getFunctionalityStatus(String status){
		return status.equals("true")?"enable":"disable";
		
	}
	
	private OrgUpdateFunctionalityDto getDTO(OrgUpdateDto orgUpdateDto) {
		return (OrgUpdateFunctionalityDto) orgUpdateDto;
	}

}
