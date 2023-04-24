package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TicketDTO {

	private Long ticketId;

	private String ticketStatus;

	private String l1Status;

	private String l2Status;

	private String requesterUserType;

	private String customerId;

	private String techUserId;

	private String organisationDetailsId;

	private String requestSubject;

	private String requestDescription;

	private String ticketCategory;

	private Long ticketCategoryId;

	private String openedby;

	private String initiatedBy;

	private String modifiedBy;

	private String comment;

	private Boolean showCommentToCustomer;

	private String reason;

//	private Date requestDate;
//
//	private Date updateDate;
//
//	private Date closedDate;
//
//	private Date dueByDate;

	private String ticketPriority;

	private Boolean isEscalated;

	private String orderId;

	private Boolean isAttachment;

	private String nationality;

	private String language;

	private String param;

	private String moduleName;

	private String ticketData;

	private String agentLevelDataId;

}
