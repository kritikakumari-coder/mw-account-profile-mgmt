package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ResidentIdType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CustomerPartyList {
	private String outhToken;
	private String msisdn;
	private String contentId;
	private String productInfo;
	private String chargingAmt;
	private String routeKey;
	private String conversationID;
	private String sourceSystem;
	private String soureTimestamp;
	private String languageCode;
	private String chargingURL;
	private String requestType;
	private String oldConversationID;
	private String rid;
	private ResidentIdType ridType;
	private Long requestId;
	private String txnId;
	private Long customerId;
	private String channel;
	private String requestIp;
	private String deviceIdentifier;

}
