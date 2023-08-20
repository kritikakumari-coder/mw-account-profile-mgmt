package com.finnomo.mw.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class MerchantPaymentLinkDTO {

	private Long id;
	private Long merchantId;
	private Long agentId;
	private String paymentLink;
	private String shortPaymentLink;
	private String paymentUniqueCode;
	private String linkUrlUniqueCode;
	private Double amount;
	private String merchantComment;
	private String requestMethod;
	private String apiName;
	private Boolean isFavourite;
	private Boolean isActive;
	private Timestamp createdTime;
	private Timestamp updatedTime;
	private String requestBody;
	private Boolean expired;

}
