package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class MerchantAgentCodeDetails {

	private Long agentId;

	private String agentCode;

	private String partnerName;

	private String mobileNumber;

	private String channel;

}