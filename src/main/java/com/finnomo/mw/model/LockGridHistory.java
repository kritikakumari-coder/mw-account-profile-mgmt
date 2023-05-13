
package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockingGrid.AMLLock;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.report.EntityListener;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@EntityListeners(EntityListener.class)
@Entity
@Table(name = "mw_locking_grid_audit")
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class LockGridHistory {

	@Id
	@Column(name = "lock_grid_hist_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long lockingGridHistId;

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

	// @CreationTimestamp
	@Column(name = "creation_timestamp")
	private Timestamp creationTimestamp;
}
