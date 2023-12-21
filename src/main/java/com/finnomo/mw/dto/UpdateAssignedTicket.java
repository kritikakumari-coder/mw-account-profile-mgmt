package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateAssignedTicket {

	private String oldAgentId;
	
	private String newAgentId;
	
	private String ticketSubCategoryId;
}
