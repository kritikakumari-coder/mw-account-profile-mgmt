package com.finnomo.mw.dto;

import lombok.*;

import java.sql.Timestamp;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class R2PPaymentLinkDTO {

	private Long id;
	private Long requesterId;
	private Long requesteeId;
	private String paymentLink;
	private String shortPaymentLink;
	private String paymentUniqueCode;
	private String linkUrlUniqueCode;
	private String deepLink;
	private Double amount;
	private String requesterRemarks;
	private String requesteeRemarks;
	private String requestMethod;
	private String apiName;
	private Boolean isFavourite;
	private Boolean isActive;
	private Timestamp createdTime;
	private Timestamp updatedTime;
	private String requestBody;
	private String status;
	private String requesteeMobile;
	private String requesteeName;
	private String requesterMobile;
	private String requesterName;
	private String paymentLinkTypeIdentifier;
	private String customerName;
	private String requestText;
	private String param1;
	private String param2;


}
