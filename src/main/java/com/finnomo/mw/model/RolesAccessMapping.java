package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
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
	

	private UserType userType;


	private Channel channel;

	
	private Boolean isAppLoginEnabled;

	
	private String orgSubType;

	private String merchantSubType;

	private String roles;

	
	private Boolean isAllowed;

	private Boolean utilityPayment;

	private Boolean cashInPOS;

	private Boolean customerPaymentPOS;

	private Boolean fundTransferCapabilitiesBO;

	private Boolean fundTransferCapabilitiesAPI;
	private Boolean internationalRemittance;


}
