package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RolesAccessMappingDto implements Serializable {

	private static final long serialVersionUID = 4424117344447224345L;

	private Long id;

	private UserType userType;

	private Channel channel;

	private Boolean isAppLoginEnabled;

	private String orgSubType;

	private String merchantSubType;

	private String roles;

	private Boolean isAllowed;

	private Boolean isActive;

	private Long agentId;

	private Long ticketId;

	private TicketStatus ticketStatus;

	private Boolean cashIn;

	private Boolean cashOut;

	private Boolean organizationRegistration;

	private Boolean customerRegistration;
}
