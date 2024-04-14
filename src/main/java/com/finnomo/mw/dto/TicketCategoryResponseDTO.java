package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.AgentDetail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketCategoryResponseDTO {

	private TicketCategoryInfo ticketCategory;

	private TicketCategoryInfo ticketSubCategory;
	
	private String moduleName;
	
	private List<AgentDetail> availableAgentList;
}
