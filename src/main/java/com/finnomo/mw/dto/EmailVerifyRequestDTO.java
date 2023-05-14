package com.finnomo.mw.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sandeep4.chauhan
 *
 */
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class EmailVerifyRequestDTO implements Serializable{ 

	private static final long serialVersionUID = 1L;

	private Long emailVerifyReqId;
	private Long customerId;
	private String token;
	private Long sendEmailCount;
	private Boolean isLinkExpired;
	private Boolean isTokenExpired;
	private Timestamp createdOn;
	private Timestamp updateTimestamp;
	private Timestamp tokenExpiredTimestamp;
	private Timestamp linkExpiredTimestamp;
}
