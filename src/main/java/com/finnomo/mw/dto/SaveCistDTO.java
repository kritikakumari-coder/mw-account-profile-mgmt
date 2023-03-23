package com.finnomo.mw.dto;

import java.io.Serializable;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SaveCistDTO implements Serializable {

	private static final long serialVersionUID = -1787545923690413486L;
	private CustomerTicketDTO customer;
	private String requesterUserType;
	private String ticketCategory;
	private String requestSubject;
	private String requestDescription;
	private List<TicketAttachmentDTO> ticketAttachments;
	private String ticketStatus;
	private String ticketPriority;
	private Long dueByDate;
	private Boolean isEscalated;
	private String orderId;
	private String nationality;
	private String language;
	private String ticketCategoryId;
	private String comment;
	private String initiatedBy;
	private String l1Status;
	private String l2Status;
	private String openedby;
	private String modifiedBy;

	private long closedDate;
	private long updateDate;
	private long requestDate;
	private String escalated;
	private String assignTo;

	private String techUserRole;
	private String param;
	private String categoryType;
	private OrganizationTicketDetails organizationDetails;
}