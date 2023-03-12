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

/**
 * @author sagar.kalra
 */

@Entity
@Table(name = "mw_customer_retry_request_detail")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class CustomerRetryRequestDetail implements Serializable {

	private static final long serialVersionUID = -2175048444647542772L;

	public enum Type {
		MOBILE, EMAIL
	}

	@JsonIgnore
	@Id
	@Column(name = "id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long id;

	@JsonIgnore
	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false)
	Timestamp updateTimestamp;

	@CreationTimestamp
	@Column(name = "created_on", nullable = false, updatable = false)
	Timestamp createdOn;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private Type type;

	@Column(name = "send_count")
	private Integer sendCount;

}
