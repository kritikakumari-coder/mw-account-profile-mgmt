package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;

@Builder
public class MerchantPaymentLinkTransactionDAO {
	
	@JsonProperty("transactionId")
	private String transactionId;
	
	@JsonProperty("amount")
	private Double amount;
	
	@JsonProperty("customerName")
	private String customerName;
	
	@JsonProperty("customerPhone")
	private String customerPhone;
	
	@JsonProperty("creationDate")
	private Long creationDate;
	
	@JsonProperty("paymentShortLink")
	private String paymentShortLink;
	
	@JsonProperty("paymentUniqueCode")
	private String paymentUniqueCode;
	
	@JsonProperty("agentId")
	private Long agentId;

}
