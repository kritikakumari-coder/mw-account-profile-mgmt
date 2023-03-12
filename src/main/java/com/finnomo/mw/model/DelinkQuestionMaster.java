package com.finnomo.mw.model;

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

import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mw_delink_question_master")
public class DelinkQuestionMaster {

	public enum ValidationType {
		LAST_TRANSACTION_DATE, LAST_ADDMONEY_AMOUNT, LAST_TRANSACTION_TYPE, REGISTERED_EMAIL, PIN_CODE
	}

	public enum InputType {
		TEXT, DATE, DROPDOWN, RADIO, CHECKBOX
	}

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_qd_Sequence", sequenceName = "ID_QD_SEQ")
	@Column(name = "id")
	private Long id;

	@Column(name = "question")
	private String question;

	@Column(name = "is_enabled", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isEnabled;

	@Column(name = "description")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "validation_type")
	private ValidationType validationType;

	@Enumerated(EnumType.STRING)
	@Column(name = "input_type")
	private InputType inputType;

	@Column(name = "input_constraint")
	private String inputConstraint;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
