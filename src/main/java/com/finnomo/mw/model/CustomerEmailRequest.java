package com.finnomo.mw.model;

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
public class CustomerEmailRequest implements Serializable{ 

	private static final long serialVersionUID = 1L;

	private Long id;
	private Long customerId;
	private String token;
	private Timestamp updateTimestamp;
	private Timestamp createdOn;
	private Integer sendEmailCount;
	private boolean linkExpired;
	private Timestamp linkExpiredTime;
	private boolean tokenExpired;
	private Timestamp tokenExpiredTime;
}
