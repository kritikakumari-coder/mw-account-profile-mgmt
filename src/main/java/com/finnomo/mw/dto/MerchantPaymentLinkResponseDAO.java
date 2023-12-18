package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Builder
@Getter
@Setter
public class MerchantPaymentLinkResponseDAO {
	
	@JsonProperty("merchantId")
	private Long merchantId;
	
	@JsonProperty("agentId")
	private Long agentId;
	
	@JsonProperty("merchantName")
	private String merchantName;
	
	@JsonProperty("merchantMobile")
	private String merchantMobile;
	
	@JsonProperty("requestedAmount")
	private Double requestedAmount;
	
	@JsonProperty("shortPaymentURL")
	private String shortPaymentUrl;
	
	@JsonProperty("paymentURL")
	private String paymentUrl;
	
	@JsonProperty("paymentUniqueCode")
	private String paymentUniqueCode;
	
	@JsonProperty("paymentUrlUniqueCode")
	private String paymentUrlUniqueCode;
	
	@JsonProperty("isActive")
	private Boolean isActive;
	
	@JsonProperty("isFavourite")
	private Boolean isFavourite;
	
	@JsonProperty("comment")
	private String comment;
	
	@JsonProperty("creationTime")
	private Long creationTime;
	
	@JsonProperty("serviceNumber")
	private String serviceNumber;
	
}
