package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mw_agent_code_config")
@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AgentCodeConfig implements Serializable {
	/**
	* 
	*/
	private static final long serialVersionUID = 8713043516341108503L;

	@Id
	@Column(name = "agent_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long agentId;

	@Column(name = "agent_code", nullable = false)
	private String agentCode;
	
	@Column(name = "agent_type", nullable = false)
	private String agentType;

	@Column(name = "partner_name")
	private String partnerName;

	@Column(name = "mobile_num")
	private String mobileNumber;

	@Column(name = "agent_channel")
	private String channel;
	
	@Column(name = "distributor")
	private String distributor;

	@JsonIgnore
	@CreationTimestamp
	@Column(name = "created_timestamp", nullable = false)
	@Getter(AccessLevel.NONE)
	private Timestamp createdTimestamp;
	
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "updated_timestamp", nullable = false)
	@Getter(AccessLevel.NONE)
	private Timestamp updatedTimestamp;

}
