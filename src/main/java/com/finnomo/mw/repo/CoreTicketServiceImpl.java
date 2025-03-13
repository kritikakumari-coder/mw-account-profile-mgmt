package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdateAssignedTicketList;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class CoreTicketServiceImpl {

	@Autowired
	private WebClientUtility webClient;

	public ResponseDTO updateBulkTicket(BulkUpdateTicketDTO ticket) {

		return webClient.updateBulkTicketDetails(CoreAPIConstants.BULK_UPDATE_TICKET, ticket);

	}

	public ResponseDTO reassignTickets(UpdateAssignedTicketList agentUpdateDto) {
		
		return webClient.reassignTickets(CoreAPIConstants.REASSIGN_TICKETS, agentUpdateDto);
	}
}
