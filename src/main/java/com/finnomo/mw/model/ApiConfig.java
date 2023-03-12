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

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.core.annotation.Order;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mw_api_config")
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ApiConfig {

	public enum ApiType {
		AUTHENTICATE, CUSTOMERONBOARD, ORGANISATIONONBOARD, AGENTONBOARD, BENEFICIARYONBOARD, TRANSACTIONONBOARD,
		GETSCREENINGSTATUS
	}

	@JsonIgnore
	@Id
	@Column(name = "config_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "config_id_Sequence")
	@SequenceGenerator(name = "config_id_Sequence", sequenceName = "ID_SEQ_CONFIG")
	private Long configId;

	@Enumerated(EnumType.STRING)
	@Column(name = "api_type", nullable = false, unique = true)
	private ApiType apiType;

	@Column(name = "api_uri", nullable = false)
	private String apiURI;

	@Order(value = 20)
	@JsonIgnore
	@CreationTimestamp
	@Column(name = "creation_date_time", nullable = false)
	Timestamp creationDateTime;

	@Order(value = 21)
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false)
	Timestamp updateTimestamp;

}
