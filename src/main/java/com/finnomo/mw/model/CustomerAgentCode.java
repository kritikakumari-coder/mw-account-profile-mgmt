package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.dto.CustomerAgentCodeDTO;
import com.finnomo.mw.report.EntityListener;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@EntityListeners(EntityListener.class)
@Entity
@Table(name = "mw_customer_agent_code")
@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class CustomerAgentCode implements Serializable {

	private static final long serialVersionUID = 1139472408185236496L;

	@Id
	@Column(name = "agent_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long agentId;

	@Column(name = "agent_code", nullable = false)
	private String agentCode;

	@Column(name = "sales_channel")
	private String salesChannel;

	@Column(name = "distributor")
	private String distributor;

	@JsonIgnore
	@CreationTimestamp
	@Column(name = "created_timestamp", nullable = false)
	private Timestamp createdTimestamp;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "updated_timestamp", nullable = false)
	@Getter(AccessLevel.NONE)
	private Timestamp updatedTimestamp;

	public void setCurrentCreateTimestamp() {
		this.createdTimestamp = new Timestamp(System.currentTimeMillis());
	}

	public void setCurrentUpdateTimestamp() {
		this.updatedTimestamp = new Timestamp(System.currentTimeMillis());
	}

	public static CustomerAgentCode buildFromDTO(CustomerAgentCodeDTO agentCodeDTO) {
		return CustomerAgentCode.builder().agentCode(agentCodeDTO.getAgentCode()).salesChannel(agentCodeDTO.getSalesChannel())
				.distributor(agentCodeDTO.getDistributor()).build();
	}
	
	public void updateFromDTO(CustomerAgentCodeDTO agentCodeDTO) {
		this.agentCode=agentCodeDTO.getAgentCode();
		this.salesChannel= agentCodeDTO.getSalesChannel();
		this.distributor= agentCodeDTO.getDistributor();
	}

}
