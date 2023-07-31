package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Locale;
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
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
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
		CustomerProfile orgProfile = customerProfileRepository.findByCustomerIdAndUserType(orgUpdateDto.getCustomerId(),
				UserType.ORGANIZATION);
		Locale language = orgProfile.getAppLanguage() != null ? new Locale(orgProfile.getAppLanguage()) : new Locale("en");
		sendSuccessCommForUpdateFunctionality(Utility.getRequestId(request), functionality, orgProfile, "approved", language);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private void sendSuccessCommForUpdateFunctionality(Long requestId,
			MerchantFunctionalityDTO currentConfig, CustomerProfile customerProfile, String ticketAction, Locale appLang) {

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
		QueueDTO notification = QueueDTO.builder().customerId(customerProfile.getCustomerId())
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
