package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.enums.TicketStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailsModel {

	private Long id;
	private Long customerId;
	private Long ticketNumber;
	private String ticketCategory;
	private TicketStatus ticketStatus;
	private Long agentLevelDataId;
	private String moduleName;
	private String referenceName;
	private Long referenceId;
	private String ticketData;
	private Timestamp updateTimestamp;
}
