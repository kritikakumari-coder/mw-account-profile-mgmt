package com.finnomo.mw.model;

import java.sql.Date;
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

	private Long ticketId;

	/** The l 1 status. */
	private String l1Status;

	/** The l 2 status. */
	private String l2Status;

	/** The requester user type. */
	private String requesterUserType;
	
	private String techuserId;
	
	private String organisationDetailsId;

	/** The request subject. */
	private String requestSubject;

	/** The request description. */
	private String requestDescription;
	
	private Long ticketCategoryId;

	private String openedby;

	private String initiatedBy;

	private String modifiedBy;

	private Long assignTo;

	private String comment;
	
	private Boolean showCommentToCustomer;

	private String reason;

	private Date requestDate;

	private Date updateDate;

	private Date closedDate;

	private Date dueByDate;

	private String ticketPriority;

	private Boolean isEscalated;

	private String orderId;

	private Boolean isAttachment;

	private String nationality;

	private String language;

	private String param;


	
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
	
