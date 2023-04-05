/**
 * 
 */
package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */
@Component
public class TicketDetailsRepository {

	@Autowired
	private WebClientUtility webClient;

	public TicketDetailsModel findByCustomerIdAndTicketNumber(Long customerId, Long ticketNumber) {

		ResponseDTO responseDto = webClient.searchTicketDetailsFromCore(
				CoreAPIConstants.TICKET + CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber)).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);

	}

	public TicketDetailsModel fetchTicketDetails(String ticketNumber, Long customerId, String ticketStatus) {
		ResponseDTO responseDto = webClient.searchTicketDetailsFromCore(
				CoreAPIConstants.TICKET + CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber))
						.ticketStatus(ticketStatus).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);
		
	}
}
