package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

//@Entity
//@Table(name = "mw_archive_locking_log")
//@Getter
//@Setter
//@ToString
//@Builder(toBuilder = true)
//@AllArgsConstructor(access = AccessLevel.PACKAGE)
//@NoArgsConstructor(access = AccessLevel.PUBLIC)
//public class ArchiveLockingLog {
//	
//	@Id
//    @Column(name = "archive_locking_log_id", nullable = false, unique = true)
//	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "id_Sequence")
//	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
//    private Long archiveLockingLogId;
//	
//	@Column(name = "mobile_number")
//	private String mobileNumber;
//	
//	@Column(name = "device_id")
//	private String deviceId;
//	
//	@JsonIgnore
//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "module_step_master_id", referencedColumnName = "module_step_id")
//	private ModuleStepMaster moduleStepMaster;
//	
//	
//	@UpdateTimestamp
//	@Column(name = "update_timestamp", nullable = false)
//	private Timestamp updateTimestamp;
//
//}
