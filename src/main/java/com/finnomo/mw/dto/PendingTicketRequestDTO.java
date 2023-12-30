package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PendingTicketRequestDTO {

	@JsonProperty("pendingTicketResponse")
	private List<TicketCategoryResponseDTO> pendingTicketResponse;
}
