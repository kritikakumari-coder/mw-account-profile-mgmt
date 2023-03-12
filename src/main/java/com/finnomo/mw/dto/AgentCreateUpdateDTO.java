package com.finnomo.mw.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class AgentCreateUpdateDTO {
	private Long id;
	@NotNull
	@NotEmpty
	private String emailId;
	@NotNull
	@NotEmpty
	private String msisdn;
	@NotNull
	@NotEmpty
	private String organizationCode;
	private String firstName;
	private String siebelUsername;
	private String roleType;
	private String storeId;
	private String agentType;
}
