package com.finnomo.mw.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class AgentCreateUpdateDTO {
	private String agentLevel;
	private String agentType;
	private String emailId;
	private String firstName;
	private String msisdn;
	private String siebelUsername;
	private String storeId;
	private String createdBy;
}
