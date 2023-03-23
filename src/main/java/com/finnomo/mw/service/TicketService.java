package com.finnomo.mw.service;

import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.OrganizationTicketDetails;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.TechUser;
import com.finnomo.mw.dto.UpdateCistDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.CustomerProfile;

public interface TicketService {
	AgentLevelDataDTO createAutoApprovedL1Data(CustomerProfile profile, BORequestType module);

	ResponseDTO callTicketingSystem(Long requestId, Long customerId, String api, SaveCistDTO cistDTO);

	OrganizationTicketDetails createOrgParam(CustomerProfile profile);

	UpdateCistDTO getUpdateTicketRequest(Long ticketId, String requesterUserType, String l1Status, String l2Status,
			String nationality, TechUser techUser, String api);

	SaveCistDTO createTicketRequest(Long requestId, Long customerId, String ticketCategory, String requestSubject,
			String requestDescription, CustomerProfile profile, String userSignup);

	ResponseDTO callTicketingSystem(Long requestId, Long customerId, String api, UpdateCistDTO cistDTO);

}
