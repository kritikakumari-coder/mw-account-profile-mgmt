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
@Table(name = "mw_delink_answer")
public class DelinkAnswer {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_ans_Sequence", sequenceName = "ID_ans_SEQ")
	@Column(name = "id")
	private Long id;

	@Column(name = "question_id")
	private Long questionId;

	@Column(name = "answer")
	private String answer;

	@Column(name = "customer_id")
	private Long customerId;

	@Column(name = "agent_level_data_id")
	private Long agentLevelDataId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "question_id", referencedColumnName = "id", insertable = false, updatable = false)
	private DelinkQuestionMaster questionDetails;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
