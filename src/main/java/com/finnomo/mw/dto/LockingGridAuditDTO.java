package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockingGrid.AMLLock;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@JsonIgnoreProperties
public class LockingGridAuditDTO {
	
	private Long lockingGridHistId;

	private String mobileNumber;

	private Long customerId;

	private LockEventType lockEventType;

	private ProfileLock profileLock;

	private TransactionLock txnLock;

	private KYCLock kycLock;

	private AMLLock amlLock;

	private Timestamp updateTimestamp;

	private Timestamp creationTimestamp;

}
