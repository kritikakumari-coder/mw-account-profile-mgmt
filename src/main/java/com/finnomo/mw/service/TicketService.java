package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.CreateTicketResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.AgentDetail;

public interface TicketService {

	SaveTicketResponse saveTicket(SaveCistDTO saveCistDTO);
	
	CreateTicketResponseDTO createTicket(HttpServletRequest request, AgentDetail agentDetail, String requesterUserType,
			BORequestType ticketCategory, String nationality, Object ticketData, List<String> ticketImages,
			String module, Boolean isAutoApproved, String customerId, String requestSubject);

}
