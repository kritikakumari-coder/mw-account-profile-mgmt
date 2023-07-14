package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.LockEventType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_locking_grid")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class MWLockingGrid implements Serializable {
	/**
	* 
	*/
	private static final long serialVersionUID = 3282907588229859469L;

	@Id
	@Column(name = "locking_grid_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long lockingGridId;

	@Column(name = "mobile_number")
	private String mobileNumber;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	@Enumerated(EnumType.STRING)
	@Column(name = "lock_event_type")
	private LockEventType lockEventType;

	@Enumerated(EnumType.STRING)
	@Column(name = "profile_lock")
	private ProfileLock profileLock;

	@Enumerated(EnumType.STRING)
	@Column(name = "txn_lock")
	private TransactionLock txnLock;

	@Enumerated(EnumType.STRING)
	@Column(name = "kyc_lock")
	private KYCLock kycLock;

	@Enumerated(EnumType.STRING)
	@Column(name = "aml_lock")
	private AMLLock amlLock;

	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false)
	private Timestamp updateTimestamp;

	@CreationTimestamp
	@Column(name = "creation_timestamp")
	private Timestamp creationTimestamp;

	@Column(name = "is_deleted", nullable = true, columnDefinition = "NUMBER(1, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private boolean deleted;

	public enum ProfileLock {
		ACTIVE, SUSPENDED, INACTIVE_TEMPLOCK, INACTIVE_PERMLOCK, INACTIVE_DORMIAT, INACTIVE_DELINKED, DEREGISTERED,
		INACTIVE_AML, INACTIVE_FRAUD, INACTIVE_F_T, INACTIVE_BLACKLIST, INACTIVE_QCBREJECT, INACTIVE_PENDINGQCB,
		INACTIVE_KYCPENDING, INACTIVE_KYCREJECT, AML_PERIODIC_REJECTED, QCB_REJECTED_DEREGISTERED,
		AML_REJECTED_DEREGISTERED, AML_FAILED_DEREGISTERED, INACTIVE_DEREGISTER;

		public static ProfileLock getProfileLock(LockEventType lockType) {

			if (validateLockTypeForQidOrPsprtOrCrExp(lockType))
				return ProfileLock.ACTIVE;

			else if (validateLockTypeForQidOrCrExp(lockType))
				return ProfileLock.SUSPENDED;

			else if (LockEventType.KYC_REJECTED.equals(lockType))
				return ProfileLock.INACTIVE_KYCREJECT;

			else if (LockEventType.DORMIAT.equals(lockType))
				return ProfileLock.INACTIVE_DORMIAT;

			else if (LockEventType.PASSPORT_REGISTRATION.equals(lockType))
				return ProfileLock.ACTIVE;

			else if (LockEventType.TEMP_LOCK.equals(lockType))
				return ProfileLock.INACTIVE_TEMPLOCK;

			else if (LockEventType.PERM_LOCK.equals(lockType))
				return ProfileLock.INACTIVE_PERMLOCK;

			else if (LockEventType.FRD_LOCK.equals(lockType))
				return ProfileLock.INACTIVE_FRAUD;

			else if (LockEventType.TXN_LOCK.equals(lockType))
				return ProfileLock.ACTIVE;

			else if (LockEventType.FRD_TXN_LOCK.equals(lockType))
				return ProfileLock.INACTIVE_F_T;

			else if (LockEventType.DELINKED.equals(lockType))
				return ProfileLock.INACTIVE_DELINKED;

			else if (LockEventType.PASSPORT_EXPIRED.equals(lockType))
				return ProfileLock.SUSPENDED;

			else if (LockEventType.PERM_BLACKLIST.equals(lockType))
				return ProfileLock.INACTIVE_BLACKLIST;

			else if (LockEventType.AML_REJECTED.equals(lockType) || LockEventType.AML_PENDING.equals(lockType)
					|| LockEventType.AML_PERIODIC_REJECTED.equals(lockType))
				return ProfileLock.INACTIVE_AML;

			else if (LockEventType.QCB_REJECTED.equals(lockType))
				return ProfileLock.INACTIVE_QCBREJECT;
			else if (LockEventType.DEREGISTER.equals(lockType))
				return ProfileLock.INACTIVE_DEREGISTER;
			return null;
		}

		private static boolean validateLockTypeForQidOrCrExp(LockEventType lockType) {
			return LockEventType.QID_EXP_GR_30D.equals(lockType) || LockEventType.CR_EXP_GR_30D.equals(lockType);
		}

		private static boolean validateLockTypeForQidOrPsprtOrCrExp(LockEventType lockType) {
			return LockEventType.QID_EXP_LE_30D.equals(lockType) || LockEventType.PSPRT_EXP_LE_30D.equals(lockType)
					|| LockEventType.CR_EXP_LE_30D.equals(lockType);
		}
	}

	public enum TransactionLock {
		UNLOCK, LOCK_EXPIRED, LOCK_TEMP, LOCK_PERMANENT, LOCK_DORMIAT, LOCK_DELINKED, LOCK_AML, LOCK_FRAUD,
		LOCK_TRANSACTION, LOCK_F_T, LOCK_BLACKLIST, LOCK_QCBREJECT, INACTIVE_PENDINGQCB, LOCK_KYCPENDING,
		LOCK_KYCREJECT, LOCK_DEREGISTER;

		public static TransactionLock getTxnLock(LockEventType lockType) {

			if (validateLockTypeForQidPsprtCrExp(lockType))
				return TransactionLock.UNLOCK;

			else if (validateLockTypeForQidOrCrExp(lockType))
				return TransactionLock.LOCK_EXPIRED;

			else if (LockEventType.DORMIAT.equals(lockType))
				return TransactionLock.LOCK_DORMIAT;

			else if (LockEventType.PASSPORT_REGISTRATION.equals(lockType))
				return TransactionLock.UNLOCK;

			else if (LockEventType.TEMP_LOCK.equals(lockType))
				return TransactionLock.LOCK_TEMP;

			else if (LockEventType.PERM_LOCK.equals(lockType))
				return TransactionLock.LOCK_PERMANENT;

			else if (LockEventType.FRD_LOCK.equals(lockType))
				return TransactionLock.LOCK_FRAUD;

			else if (LockEventType.TXN_LOCK.equals(lockType))
				return TransactionLock.LOCK_TRANSACTION;

			else if (LockEventType.KYC_REJECTED.equals(lockType))
				return TransactionLock.LOCK_KYCREJECT;

			else if (LockEventType.FRD_TXN_LOCK.equals(lockType))
				return TransactionLock.LOCK_F_T;

			else if (LockEventType.DELINKED.equals(lockType))
				return TransactionLock.LOCK_DELINKED;

			else if (LockEventType.PASSPORT_EXPIRED.equals(lockType))
				return TransactionLock.LOCK_EXPIRED;

			else if (LockEventType.AML_REJECTED.equals(lockType) || LockEventType.AML_PENDING.equals(lockType)
					|| LockEventType.AML_PERIODIC_REJECTED.equals(lockType))
				return TransactionLock.LOCK_AML;

			else if (LockEventType.PERM_BLACKLIST.equals(lockType))
				return TransactionLock.LOCK_BLACKLIST;

			else if (LockEventType.QCB_REJECTED.equals(lockType)) {
				return TransactionLock.LOCK_QCBREJECT;
			} else if (LockEventType.DEREGISTER.equals(lockType)) {
				return TransactionLock.LOCK_DEREGISTER;
			}
			return null;
		}

		private static boolean validateLockTypeForQidOrCrExp(LockEventType lockType) {
			return LockEventType.QID_EXP_GR_30D.equals(lockType) || LockEventType.CR_EXP_GR_30D.equals(lockType);
		}

		private static boolean validateLockTypeForQidPsprtCrExp(LockEventType lockType) {
			return LockEventType.QID_EXP_LE_30D.equals(lockType) || LockEventType.PSPRT_EXP_LE_30D.equals(lockType)
					|| LockEventType.CR_EXP_LE_30D.equals(lockType);
		}
	}

	public enum KYCLock {
		ACTIVE, INACTIVE, NA, PENDING;

		public static KYCLock getKycLock(LockEventType lockType) {
			if (LockEventType.QID_EXP_LE_30D.equals(lockType) || LockEventType.DORMIAT.equals(lockType)
					|| LockEventType.PSPRT_EXP_LE_30D.equals(lockType)
					|| LockEventType.PASSPORT_REGISTRATION.equals(lockType) || LockEventType.TEMP_LOCK.equals(lockType)
					|| LockEventType.PERM_LOCK.equals(lockType) || LockEventType.FRD_LOCK.equals(lockType)
					|| LockEventType.TXN_LOCK.equals(lockType) || LockEventType.FRD_TXN_LOCK.equals(lockType)
					|| LockEventType.DELINKED.equals(lockType) || LockEventType.CR_EXP_LE_30D.equals(lockType)
					|| LockEventType.DEREGISTER.equals(lockType))
				return KYCLock.ACTIVE;

			else if (LockEventType.QID_EXP_GR_30D.equals(lockType) || LockEventType.PASSPORT_EXPIRED.equals(lockType)
					|| LockEventType.PERM_BLACKLIST.equals(lockType) || LockEventType.CR_EXP_GR_30D.equals(lockType)
					|| LockEventType.KYC_REJECTED.equals(lockType))
				return KYCLock.INACTIVE;

			return KYCLock.NA;
		}
	}

	public enum AMLLock {
		REJECT, CLEAN, NA;

		public static AMLLock getAmlLock(LockEventType lockType) {

			if (LockEventType.QID_EXP_LE_30D.equals(lockType) || LockEventType.QID_EXP_GR_30D.equals(lockType)
					|| LockEventType.PSPRT_EXP_LE_30D.equals(lockType)
					|| LockEventType.PASSPORT_REGISTRATION.equals(lockType) || LockEventType.TEMP_LOCK.equals(lockType)
					|| LockEventType.PERM_LOCK.equals(lockType) || LockEventType.FRD_LOCK.equals(lockType)
					|| LockEventType.TXN_LOCK.equals(lockType) || LockEventType.FRD_TXN_LOCK.equals(lockType)
					|| LockEventType.PASSPORT_EXPIRED.equals(lockType) || LockEventType.KYC_REJECTED.equals(lockType)
					|| LockEventType.DORMIAT.equals(lockType) || LockEventType.DELINKED.equals(lockType)
					|| LockEventType.PERM_BLACKLIST.equals(lockType)
					|| LockEventType.AML_PERIODIC_APPROVED.equals(lockType)
					|| LockEventType.CR_EXP_LE_30D.equals(lockType) || LockEventType.CR_EXP_GR_30D.equals(lockType)
					|| LockEventType.DEREGISTER.equals(lockType)) {
				return AMLLock.CLEAN;
			} else if (LockEventType.AML_REJECTED.equals(lockType)
					|| LockEventType.AML_PERIODIC_REJECTED.equals(lockType)) {
				return AMLLock.REJECT;
			}

			return AMLLock.NA;
		}
	}
}
