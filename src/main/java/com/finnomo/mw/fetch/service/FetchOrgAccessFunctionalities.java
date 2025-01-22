/**
 * 
 */
package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrgAccessFunctionalities;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.repo.TicketDetailsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class FetchOrgAccessFunctionalities implements FetchUserService {

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;

	@Autowired
	private TicketDetailsRepository ticketDetailsRepository;
	
	@Autowired
	private RolesAccessMappingRepository rolesAccessMappingRepository;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,Pageable pageable) {
		Long orgCode = fetchDto.getOrganizationId() ==null ? null :Long.valueOf(fetchDto.getOrganizationId());
		Long ticketNumber = fetchDto.getTicketNumber()==null ? null :Long.valueOf(fetchDto.getTicketNumber());
		try {
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);

			OrganizationDetails orgDetails = organizationDetailsRepo.findByOrgId(orgCode);
			RolesAccessMapping orgAccessFunctionalities ;
			if (orgDetails != null) {
				
				if (fetchDto.getTicketNumber() != null) {
					TicketDetailsModel ticketDetail = fetchTicketDetailsByCustomerIdAndTicketId(orgCode, ticketNumber);
					log.info("Organisation with ticket Id  {}  is   {}", fetchDto.getTicketNumber(),ticketDetail);
					if (ticketDetail == null)
						return;
					orgAccessFunctionalities = rolesAccessMappingRepository
							.findByOrganizationCodeAndTicketId(orgCode, ticketNumber);
				} else {
					log.info(" FetchingOrganisation access fun for orgcode  {}", orgCode);

					orgAccessFunctionalities = rolesAccessMappingRepository
							.findByOrganizationCodeAndIsActive(orgCode, true);
				}
				if (orgAccessFunctionalities ==null)
				{
					if(orgDetails.isDigitalCapabilities())
						orgMasterDataObject.setOrgAccessFunctionalities(OrgAccessFunctionalities.builder()
								.digitalCapabilities(orgDetails.isDigitalCapabilities())
								.fundTransferApiCapabilities(orgDetails.isFundTransferApiCapabilities())
								.fundTransferBoCapabilities(orgDetails.isFundTransferBoCapabilities())
								.build());
					return;
				}
					
			} else {
				log.info("Organisation is not registered  {}", orgCode);
				orgMasterDataObject.setOrgAccessFunctionalities(null);
				return;
			}
			orgMasterDataObject.setOrgAccessFunctionalities(OrgAccessFunctionalities.builder()
					.cashIn(orgAccessFunctionalities.getCashIn()).cashOut(orgAccessFunctionalities.getCashOut())
					.digitalCapabilities(orgDetails.isDigitalCapabilities())
					.fundTransferApiCapabilities(orgDetails.isFundTransferBoCapabilities())
					.fundTransferBoCapabilities(orgDetails.isFundTransferBoCapabilities())
					.organizationRegistration(orgAccessFunctionalities.getOrganizationRegistration())
					.customerRegistration(orgAccessFunctionalities.getCustomerRegistration())
					.ticketStatus(orgAccessFunctionalities.getTicketStatus())
					.utilityPayment(orgAccessFunctionalities.getUtilityPayment())
					.cashInPOS(orgAccessFunctionalities.getCashInPOS())
					.customerPaymentPOS(orgAccessFunctionalities.getCustomerPaymentPOS())
					.fundTransferBoCapabilities(orgAccessFunctionalities.getFundTransferCapabilitiesBO())
					.fundTransferApiCapabilities(orgAccessFunctionalities.getFundTransferCapabilitiesAPI()).build());

		} catch (Exception e) {
			log.info(
					"Error encountered in fetchOrganisationAccessFunctionalities for organisationCode {} , exception :{} ",
					orgCode, e.getMessage());
		}
	}

	private TicketDetailsModel fetchTicketDetailsByCustomerIdAndTicketId(Long customerId, Long ticketNumber) {
		try {
			TicketDetailsModel ticketDetails = ticketDetailsRepository.findByCustomerIdAndTicketNumber(customerId,
					ticketNumber);
			log.info("fetchTicketDetailsByTicketIdAndCustomerId request,customerId {} ticketNo :{}", customerId,
					ticketNumber);
			return ticketDetails;
		} catch (Exception e) {
			log.error(
					ApplicationConstants.LOG_PREFIX
							+ ",  There was some error in fetchTicketDetailsByTicketIdAndCustomerId, error:{}",
					null, null, null, e.getMessage());
			return null;
		}
	}

}
