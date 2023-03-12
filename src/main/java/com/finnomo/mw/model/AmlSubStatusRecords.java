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
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ThirdPartyStatus;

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
@Table(name = "mw_aml_sub_status_records")
public class AmlSubStatusRecords implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 308097611482395343L;

	public enum Mode {
		PERIODIC, NORMAL, RETRY, CALLBACK, RFI_RESUBMIT, TICKET
	}

	@Id
	@JsonIgnore
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq")
	@SequenceGenerator(name = "id_seq", sequenceName = "id_seq")
	@Column(name = "id")
	private Long id;

	@Column(name = "mw_regulatory_request_id")
	private Long mwRegulatoryRequest;

	@Enumerated(EnumType.STRING)
	@Column(name = "modes")
	private Mode modes;

	@Enumerated(EnumType.STRING)
	@Column(name = "aml_status")
	private ThirdPartyStatus amlStatus;

	@Column(name = "aml_code")
	private String amlCode;

	@Column(name = "rfi_flag")
	private String rfiFlag;

	@Column(name = "rfi_tags")
	private String rfiTags;

	@Column(name = "aml_message")
	private String amlMessage;

	@JsonIgnore
	@CreationTimestamp
	@Column(name = "creation_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp creationTimestamp;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp updateTimestamp;
}
