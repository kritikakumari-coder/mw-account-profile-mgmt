package com.finnomo.mw.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCistDTO {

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

	private Boolean isAttachment;
	private String reason;
	private TechUser techUser;
	private String techUserRole;
	private Long ticketId;

}