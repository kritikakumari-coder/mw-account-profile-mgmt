package com.finnomo.mw.dto;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.RegulatoryRequestType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.AmlSubStatusRecords;
import com.finnomo.mw.model.RegulatoryRequestSteps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "mw_regulatory_request")
public class RegulatoryRequestDTO implements Serializable {

	private static final long serialVersionUID = 6296355849952269040L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq")
	@SequenceGenerator(name = "id_seq", sequenceName = "id_seq")
	@Column(name = "id")
	private Long id;

	@Column(name = "MODULE_NAME")
	private String moduleName;

	@Column(name = "customer_id")
	private Long customerId;

	@Enumerated(EnumType.STRING)
	@Column(name = "action")
	private ActionType action;

	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private ThirdPartyStatus status;

	@Column(name = "message")
	private String message;

	@OneToMany(mappedBy = "mwRegulatoryRequest", cascade = CascadeType.ALL)
	private List<AmlSubStatusRecords> amlSubStatusRecords;

	@OneToMany(mappedBy = "mwRegulatoryRequest", cascade = CascadeType.ALL)
	private List<RegulatoryRequestSteps> regulatoryRequestStep;

	@Column(name = "message_id")
	private String messageId;

	@Column(name = "request_id")
	private Long requestId;

	@Column(name = "retry_cntr")
	private Integer retryCounter;

	@Column(name = "is_rfi_resubmit", columnDefinition = "NUMBER(1, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isRfiResubmit;

	@Column(name = "rfi_flag", columnDefinition = "NUMBER(1, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean rfiFlag;

	@Column(name = "DTO_TYPE")
	private String dtoType;

	@Column(name = "DTO_DATA")
	private String dtoData;

	@Column(name = "rejection_reason")
	private String rejectionReason;

	@Column(name = "TRANSACTION_ID")
	private String transactionId;

	@Column(name = "reference_Id")
	private String referenceId;

	@Enumerated(EnumType.STRING)
	@Column(name = "regulatory_request_type")
	private RegulatoryRequestType regulatoryRequestType;

	@JsonIgnore
	@CreationTimestamp
	@Column(name = "creation_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp creationTimestamp;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp updateTimestamp;

}
