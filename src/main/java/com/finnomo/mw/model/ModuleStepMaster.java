package com.finnomo.mw.model;

import java.sql.Timestamp;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mw_module_step_master")
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class ModuleStepMaster {
	
	@Id
    @Column(name = "module_step_id", nullable = false, unique = true)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
    private Long moduleStepId;
	
	@JsonIgnore
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "module_master_id", referencedColumnName = "module_master_id")
	private ModuleMaster module;
	
	@Column(name = "step_name")
	private String stepName;
	
	@Column(name = "step_required")
	private boolean stepRequired;
	
	@Column(name = "is_txn_code_required")
	private boolean isTxnCodeRequired;
	
	@Column(name = "step_condition")
	private String stepCondition;
	
	@Column(name = "step_sequence")
	private int stepSequence;
	
	@Column(name = "uri")
	private String uri;
	
	//In Minutes
	@Column(name = "locking_period")
	private Integer lockingPeriod;

	@Column(name = "max_allowed_FailedAttempt")
	private Integer maxAllowedFailedAttempt;
	
	@CreationTimestamp
	@Column(name = "creation_time", nullable = false)
	private Timestamp creationTime;
	

	@JsonIgnore
	@OneToMany(mappedBy = "moduleStepMaster", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<ArchiveLockingLog> archiveLockingLogs;

	@JsonIgnore
	@OneToMany(mappedBy = "moduleStepMaster", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<ModuleAuditLog> moduleAuditLogs;

}
