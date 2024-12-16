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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_agent_code_config")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AgentCodeConfig implements Serializable {

	public enum AgentType {
		MERCHANT, CUSTOMER
	}

	private static final long serialVersionUID = 8713043516341108503L;

	@Id
	@Column(name = "agent_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long agentId;

	@Column(name = "agent_code", nullable = false)
	private String agentCode;

	@Enumerated(EnumType.STRING)
	@Column(name = "agent_type", nullable = false)
	private AgentType agentType;

	@Column(name = "mobile_num")
	private String mobileNum;

	@Column(name = "agent_channel")
	private String agentChannel;

	@Column(name = "distributor")
	private String distributor;

	@CreationTimestamp
	@JsonIgnore
	@Column(name = "created_timestamp", nullable = false)
	private Timestamp createdTimestamp;

	@UpdateTimestamp
	@JsonIgnore
	@Column(name = "updated_timestamp", nullable = false)
	private Timestamp updatedTimestamp;

}
