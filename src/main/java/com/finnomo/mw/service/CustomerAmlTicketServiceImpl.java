package com.finnomo.mw.service;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.model.CustomerProfile;

@Service
public class CustomerAmlTicketServiceImpl implements AmlTicketService {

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
			return cistDTO;

		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public SaveCistDTO createTicket(Long requestId, CustomerProfile profile, String referenceId) {
		try {
			SaveCistDTO cistDTO = new SaveCistDTO();
			cistDTO.setCustomerId(profile.getCustomerId().toString());
			cistDTO.setRequesterUserType("L1");
			cistDTO.setTicketCategory(ApplicationConstants.AML_PENDING_FOR_CUSTOMER_ON_BOARD);
			cistDTO.setRequestSubject(ApplicationConstants.AML_TICKET_SUBJECT);
			cistDTO.setRequestDescription(ApplicationConstants.AML_DESCRIPTION_FOR_CUSTOMER_ON_BOARD);
			cistDTO.setNationality(profile.getCustomerNationality());
			cistDTO.setL1Status(ApplicationConstants.Status.APPROVED);
			return cistDTO;
		} catch (Exception e) {
			return null;
		}

	}
}