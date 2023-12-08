package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class CoreTicketServiceImpl {

	@Autowired
	private WebClientUtility webClient;

	public ResponseDTO updateBulkTicket(List<TicketDTO> ticket) {

		return webClient.updateBulkTicketDetails(CoreAPIConstants.BULK_UPDATE_TICKET, ticket);

	}
}
