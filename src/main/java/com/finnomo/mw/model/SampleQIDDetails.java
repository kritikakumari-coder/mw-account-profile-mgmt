package com.finnomo.mw.model;

import java.sql.Date;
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

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ResidentIdType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_sample_qid_details")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class SampleQIDDetails {
	@Id
	@Column(name = "sample_qid_details_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long sampleQIDDetailId;

	@JsonIgnore
	@Column(name = "type")
	private String type;

	@JsonIgnore
	@Column(name = "first_name")
	private String firstName;

	@JsonIgnore
	@Column(name = "family_name")
	private String familyName;

	@JsonIgnore
	@Column(name = "second_name")
	private String secondName;

	@JsonIgnore
	@Column(name = "third_name")
	private String thirdName;

	@JsonIgnore
	@Column(name = "fourth_name")
	private String fourthName;

	@JsonIgnore
	@Column(name = "gender")
	private String gender;

	@JsonIgnore
	@Column(name = "nationality")
	private String nationality;

	@Column(name = "date_of_birth")
	private Date dateOfBirth;

	@Column(name = "expiry_date")
	private Date expiryDate;

	@JsonIgnore
	@Column(name = "qid", nullable = false)
	private String qid;

	@Enumerated(EnumType.STRING)
	@Column(name = "resident_id_type")
	private ResidentIdType residentIdType;

	@JsonIgnore
	@Column(name = "txn_code")
	private String txnCode;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, updatable = false)
	Timestamp updateTimestamp;
}
