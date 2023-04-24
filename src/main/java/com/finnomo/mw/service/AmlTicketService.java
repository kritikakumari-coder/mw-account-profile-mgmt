package com.finnomo.mw.service;

import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.model.CustomerProfile;

public interface AmlTicketService {
	SaveCistDTO createTicket(Long requestId, CustomerProfile profile, String referenceId);
}
