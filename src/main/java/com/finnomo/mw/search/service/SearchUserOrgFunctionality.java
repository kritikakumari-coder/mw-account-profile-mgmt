package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrgBOAccessFunctionalityDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrgFunctionality implements SearchUserService {

	@Autowired
	private RolesAccessMappingRepository rolesAccessMappingRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("searching user Functionality : {}", profile.getCustomerId());

		RolesAccessMapping rolesAccessMapping = rolesAccessMappingRepository
				.findByOrganizationCodeAndIsActive(profile.getCustomerId(), Boolean.TRUE);

		OrgBOAccessFunctionalityDTO boAccessFunctionalityDTO = null;
		if (rolesAccessMapping == null) {
			log.info("rolesaccess Mapping is null for customerId: {}", profile.getCustomerId());
			boAccessFunctionalityDTO = OrgBOAccessFunctionalityDTO.builder().cashIn(false).cashOut(false)
					.digitalCapabilities(false).customerRegistration(false).organizationRegistration(false)
					.cashInPOS(false).utilityPayment(false).customerPaymentPOS(false).ticketStatus(null).build();
		} else {
			boAccessFunctionalityDTO = OrgBOAccessFunctionalityDTO.builder().cashIn(rolesAccessMapping.getCashIn())
					.cashOut(rolesAccessMapping.getCashOut())
					.customerRegistration(rolesAccessMapping.getCustomerRegistration())
					.organizationRegistration(rolesAccessMapping.getOrganizationRegistration())
					.digitalCapabilities(rolesAccessMapping.getDigitalCapabilities())
					.ticketStatus(Utility.valueOf(rolesAccessMapping.getTicketStatus()))
					.customerPaymentPOS(rolesAccessMapping.getCustomerPaymentPOS())
					.cashInPOS(rolesAccessMapping.getCashInPOS()).utilityPayment(rolesAccessMapping.getUtilityPayment())
					.fundTransferBoCapabilities(rolesAccessMapping.getFundTransferCapabilitiesBO())
					.fundTransferApiCapabilities(rolesAccessMapping.getFundTransferCapabilitiesAPI())
					.internationalRemittance(rolesAccessMapping.getInternationalRemittance())
					.build();
		}

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		organizationSearchMasterDataObject.setOrgAccessFunctionalityDTO(boAccessFunctionalityDTO);

		log.info("searching user is done Functionality : {}", profile.getCustomerId());
	}

}
