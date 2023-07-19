package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

//@Entity
//@Table(name = "mw_module_audit_log")
//@Getter
//@Setter
//@ToString
//@Builder(toBuilder = true)
//@AllArgsConstructor(access = AccessLevel.PACKAGE)
//@NoArgsConstructor(access = AccessLevel.PUBLIC)
//public class ModuleAuditLog {
//
//	public enum ModuleAuditStatus {
//		SUCCESS, FAILURE, INPROCESS, INITIATED
//	}
//
//	@SuppressWarnings("unused")
//	private static final long serialVersionUID = 6473617114449240858L;
//
//	@Id
//	@Column(name = "module_audit_log_id", nullable = false, unique = true)
//	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
//	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
//	private Long moduleAuditLogId;
//
//	@Column(name = "txn_code", nullable = false)
//	private String txnCode;
//
//	@Column(name = "mobile_number", nullable = false)
//	private String mobileNumber;
//
//	@Column(name = "device_id")
//	private String deviceId;
//
//	@Column(name = "request_id")
//	private Long requestId;
//
//	@Column(name = "customer_id")
//	private Long customerId;
//
//	@JsonIgnore
//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "module_step_master_id", referencedColumnName = "module_step_id")
//	private ModuleStepMaster moduleStepMaster;
//
//	@Enumerated(EnumType.STRING)
//	@Column(name = "status")
//	private ModuleAuditStatus status;
//
//	@CreationTimestamp
//	@Column(name = "creation_time", nullable = false)
//	private Timestamp creationTime;
//
//	@Version
//	@Column(name = "lock_version")
//	private Integer lockVersion;
//
//}
