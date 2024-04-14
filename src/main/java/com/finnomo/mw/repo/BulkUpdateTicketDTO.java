package com.finnomo.mw.repo;

import java.util.List;

import com.finnomo.mw.dto.TicketDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkUpdateTicketDTO {

	private List<TicketDTO> userTicketListDTO;
	
}
