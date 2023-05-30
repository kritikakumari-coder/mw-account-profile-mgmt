package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentUpdateReqDTO {

	private Long agentId;
	private String agentRole;
    private String emailId;
    private String fullName;
    private String mobile;
    private String siebelUsername;
    private Long storeId;
    private String customerId;

}

