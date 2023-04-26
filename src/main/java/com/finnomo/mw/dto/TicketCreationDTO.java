package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TicketCreationDTO {
	private String approveReason;

	private ApprovalStatus approveStatus;

	private String approveComment;

	private BORequestType requestType;
}
