package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.LockEventType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LockingGridDTO {

	private Long lockingGridId;

	private String mobileNumber;

	private Long customerId;

	private LockEventType lockEventType;

	private ProfileLock profileLock;

	private TransactionLock txnLock;

	private KYCLock kycLock;

	private AMLLock amlLock;

	private Timestamp updateTimestamp;

	private Timestamp creationTimestamp;

	private Boolean isDeleted;

	public enum ProfileLock {
		ACTIVE, SUSPENDED, INACTIVE_TEMPLOCK, INACTIVE_PERMLOCK, INACTIVE_DORMIAT, INACTIVE_DELINKED, DEREGISTERED,
		INACTIVE_AML, INACTIVE_FRAUD, INACTIVE_F_T, INACTIVE_BLACKLIST, INACTIVE_QCBREJECT, INACTIVE_PENDINGQCB,
		INACTIVE_KYCPENDING, INACTIVE_KYCREJECT, AML_PERIODIC_REJECTED, QCB_REJECTED_DEREGISTERED,
		AML_REJECTED_DEREGISTERED, AML_FAILED_DEREGISTERED, INACTIVE_DEREGISTER;

	}

	public enum TransactionLock {
		UNLOCK, LOCK_EXPIRED, LOCK_TEMP, LOCK_PERMANENT, LOCK_DORMIAT, LOCK_DELINKED, LOCK_AML, LOCK_FRAUD,
		LOCK_TRANSACTION, LOCK_F_T, LOCK_BLACKLIST, LOCK_QCBREJECT, INACTIVE_PENDINGQCB, LOCK_KYCPENDING,
		LOCK_KYCREJECT, LOCK_DEREGISTER;

	}

	public enum KYCLock {
		ACTIVE, INACTIVE, NA, PENDING;

	}

	public enum AMLLock {
		REJECT, CLEAN, NA;

	}

}
