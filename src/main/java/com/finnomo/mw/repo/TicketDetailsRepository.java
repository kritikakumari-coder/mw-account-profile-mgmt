/**
 * 
 */
package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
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
				CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber)).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);

	}

	public TicketDetailsModel fetchTicketDetails(String ticketNumber, Long customerId, String ticketStatus) {
		ResponseDTO responseDto = webClient.searchTicketDetailsFromCore(
				CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber))
						.ticketStatus(ticketStatus).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);
		
	}
	
	public List<TicketDetailsModel> searchTickets(SearchUserTicketDTO searchUserTicketDTO) {
		ResponseDTO responseDTO = webClient.searchTicketDetailsFromCore(CoreAPIConstants.SEARCH_TICKET,
				searchUserTicketDTO);
		return webClient.getInstances(responseDTO, TicketDetailsModel.class);
	}

	public SaveTicketResponse saveTicket(SaveCistDTO saveCistDTO) {
		ResponseDTO responseDTO = webClient.saveTicket(CoreAPIConstants.SAVE_TICKET, saveCistDTO);
		return webClient.getFirstInstance(responseDTO, SaveTicketResponse.class);
	}
}
