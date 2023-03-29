package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.enums.TicketStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RolesAccessMapping {

	private Long id;
	private Long organizationCode;
	private Boolean isActive;
	private Long agentId;
	private Long ticketId;
	private TicketStatus ticketStatus;
	private Boolean cashIn;
	private Boolean cashOut;
	private Boolean organizationRegistration;
	private Boolean customerRegistration;
	private Boolean digitalCapabilities;
	private Timestamp creationDateTime;
	private Timestamp updatedDateTime;
}
