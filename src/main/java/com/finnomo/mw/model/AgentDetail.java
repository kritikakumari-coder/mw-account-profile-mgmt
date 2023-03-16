package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentDetail implements Serializable {

	private static final long serialVersionUID = -7549265453831248834L;
	
	private Long agentDetailId;

	private Long customerId;
	
	private Long storeId;

	private String email;

	private String mobile;

	private String agentName;

	private String agentCode;
	
	private String agentLevel;
	
	private String techUserId;

	private UserType userType;
	
	private UserSubType userSubType;

	private String organizationId;

	@CreationTimestamp
	@Column(name = "created_on", nullable = false, updatable = false)
	Timestamp createdOn;

	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, updatable = true)
	Timestamp updateTimestamp;
}
