package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class RolesAccessMapping implements Serializable {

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
	private Timestamp creationDateTime;
	private Timestamp updatedDateTime;
	private Long organisationCode;

}
