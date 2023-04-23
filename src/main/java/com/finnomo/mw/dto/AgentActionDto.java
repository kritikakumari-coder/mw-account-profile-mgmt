package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.TicketDetailsModel;

import lombok.Getter;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
public class AgentActionDto {

	private String approveReason;
	private ApprovalStatus approveStatus;
	private String approveComment;
	private Long ticketId;
	private Boolean isCheckerReqd;

	private BORequestType requestType;

//	internal use
	private Long customerId;
	@JsonIgnore
	private CustomerProfile customerProfile;

	private Long agentId;
	@JsonIgnore
	private AgentDetail agentDetail;
	
	@JsonIgnore
	private TicketDetailsModel ticketDetailsModel;

}
