package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDetail implements Serializable {

	public enum UserDetailType {
		SELF_USER, AGENT_USER, POS_USER
	}

	private static final long serialVersionUID = 5135790550161803612L;

	private Long userDetailId;
	private String email;
	private String mobile;
	private Timestamp createdOn;
	private Timestamp updateTimestamp;
	private String referenceId;
	private String username;
	private UserDetailType loginType;
	private UserType userType;
	private UserSubType userSubType;
	private Long customerId;
	private Boolean isDeleted;

}
