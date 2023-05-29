package com.finnomo.mw.model;

import java.sql.Timestamp;
import java.util.UUID;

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

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mw_journey_customer_mapping")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class JourneyCustomerIdMapping {

//	use this constructor to create instance
	public JourneyCustomerIdMapping(Long customerId) {
		this.customerId = customerId;
		this.journeyCode = UUID.randomUUID().toString();
		this.status = JourneyStatus.ACTIVE;
	}

	public enum JourneyStatus {
		ACTIVE, INACTIVE
	}

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq")
	@SequenceGenerator(name = "id_seq", sequenceName = "id_seq")
	@Column(name = "id")
	private Long id;

	@Column(name = "journey_code", nullable = false)
	private String journeyCode;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private JourneyStatus status;

	@CreationTimestamp
	@Column(name = "created_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp createdTimestamp;
	
	public void deactivate() {
		this.status = JourneyStatus.INACTIVE;
	}

}
