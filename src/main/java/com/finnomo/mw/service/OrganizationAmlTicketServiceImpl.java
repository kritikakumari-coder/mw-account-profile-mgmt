package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.OrganizationTicketDetails;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

@Service
public class OrganizationAmlTicketServiceImpl implements AmlTicketService {

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Override
	public SaveCistDTO createTicket(Long requestId, CustomerProfile profile, String referenceId) {
		try {
			SaveCistDTO cistDTO = new SaveCistDTO();

			cistDTO.setCustomerId(profile.getCustomerId().toString());
			OrganizationTicketDetails orgTicketDetails = createOrgParam(profile);
			cistDTO.setOrgId(orgTicketDetails.getOrgId().toString());
			cistDTO.setRequesterUserType("L1");
			cistDTO.setTicketCategory(ApplicationConstants.AML_PENDING_FOR_ORGANIZATION_ON_BOARD);
			cistDTO.setRequestSubject(ApplicationConstants.AML_TICKET_SUBJECT);
			cistDTO.setRequestDescription(ApplicationConstants.AML_DESCRIPTION_FOR_ORGANIZATION_ON_BOARD);
			cistDTO.setNationality(profile.getCustomerNationality());
			cistDTO.setL1Status(ApplicationConstants.Status.APPROVED);
			return cistDTO;
		} catch (Exception e) {
			return null;
		}
	}

	public OrganizationTicketDetails createOrgParam(CustomerProfile profile) {

		OrganizationTicketDetails orgTicketDetails = new OrganizationTicketDetails();

		OrganizationDetails orgDetail = organizationDetailsRepository.findByOrgId(profile.getCustomerId());

		orgTicketDetails.setOrgCode(profile.getCustomerId().toString());
		orgTicketDetails.setOrgContactNumber(profile.getMobile());
		orgTicketDetails.setOrgEmail(profile.getEmail());
		orgTicketDetails.setOrgName(profile.getFirstName());
		orgTicketDetails.setOrgNationality(profile.getCustomerNationality());
		if (orgDetail != null) {
			orgTicketDetails.setOrgExpiry(orgDetail.getCrExpiry());
			orgTicketDetails.setOrgId(orgDetail.getId());
			orgTicketDetails.setOrgSubType(orgDetail.getOrgSubType().toString());
			orgTicketDetails.setOrgType(orgDetail.getOrgType().toString());
		}

		return orgTicketDetails;
	}

	public SaveCistDTO createTicketRequest(CustomerProfile profile, String ticketCategory, String requestSubject,
			String requestDescription) {

		try {
			SaveCistDTO cistDTO = new SaveCistDTO();

			cistDTO.setCustomerId(profile.getCustomerId().toString());
			cistDTO.setRequesterUserType("CUST");
			cistDTO.setTicketCategory(ticketCategory);
			cistDTO.setRequestSubject(requestSubject);
			cistDTO.setRequestDescription(requestDescription);
			cistDTO.setNationality(profile.getCustomerNationality());
			OrganizationTicketDetails orgTicketDetails = createOrgParam(profile);

			cistDTO.setOrgId(orgTicketDetails.getOrgId().toString());
			return cistDTO;

		} catch (Exception e) {
			return null;
		}
	}
}