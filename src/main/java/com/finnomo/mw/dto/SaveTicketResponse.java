package com.finnomo.mw.dto;

import java.util.ArrayList;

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
public class SaveTicketResponse {

	private Long ticketId;
	private CustomerTicketDTO customer;
	private String ticketStatus;
	private String ticketPriority;
	private String requesterUserType;
	private String openedby;
	private TechUser techUser;
	private String l1Status;
	private String l2Status;
	private String modifiedBy;
	private String requestSubject;
	private String requestDescription;
	private String ticketCategory;
	private String dueByDate;
	private String closedDate;
	private Long updateDate;
	private Long requestDate;
	private String comment;
	private String orderId;
	private boolean isAttachment;
	ArrayList<Object> ticketAttachments;
	private boolean escalated;

}