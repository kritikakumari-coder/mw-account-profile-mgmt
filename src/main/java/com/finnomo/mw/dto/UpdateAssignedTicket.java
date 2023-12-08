package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateAssignedTicket {

	private String oldAgentId;
	
	private String newAgentId;
	
	private String ticketSubCategoryId;
}
