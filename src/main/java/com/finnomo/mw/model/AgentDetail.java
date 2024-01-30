package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ResidentIdType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentDetail implements Serializable {

	public enum AgentLevel {
		L0, L1, L2, BOTH;
	}

	private static final long serialVersionUID = -7549265453831248834L;

	private Long agentDetailId;
	private Long customerId;
	private Long storeId;
	private String email;
	private String mobile;
	private String agentName;
	private String agentCode;
	private AgentLevel agentLevel;
	private String techUserId;
	private String agentRole;
	private String userSubType;
	private String organizationId;
	private String isDeleted;
	private String additionalName;
	private String createdBy;
	private Timestamp createdOn;
	@JsonIgnore
	private Timestamp updateTimestamp;
	private String agentStatus;
	private Timestamp lastLogin;
	private String storeName;
	private ResidentIdType idType;
	private String idNumber;
	private String ecrAgentName;
	private Long resetAttempt;
	private String passwordLink;
	private Timestamp lastEmailSentTime;
	
	// CR261
	private String lastLongitude;
	private String lastLatitude;
	private String ipAddress;
	private String deviceId;
}
