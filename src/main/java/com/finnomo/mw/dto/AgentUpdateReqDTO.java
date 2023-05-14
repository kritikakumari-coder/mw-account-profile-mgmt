package com.finnomo.mw.dto;

import com.finnomo.mw.model.AgentDetail.AgentLevel;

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

	private Long id;
	private AgentLevel agentLevel;
	private String agentType;
    private String createTechUser;
    private String emailId;
    private String firstName;
    private String msisdn;
    private String organisationId;
    private String siebelUsername;
    private String storeId;
    private String createdBy;
    private String organizationCode;
    private String dataAccess;

}

