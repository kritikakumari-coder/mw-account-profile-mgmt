package com.finnomo.mw.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.sql.Timestamp;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "MW_TRANSACTION_CONFIGURATION")
public class TransactionConfigurationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	@Column(name = "id")
	private Long id;
	@Column(name = "TRANSACTION_TYPE")
	private String transactionType; //transactionType
	@Column(name = "PARAM1")
	private String param1; //disable popup text
	@Column(name = "EXPIRY_DAYS")
	private Long expiryDays; //expiryDays
	@Column(name = "REQUEST_PER_DAY")
	private Long requestPerDay; // number of requests allowed per day
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "CREATION_TIMESTAMP", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	private Timestamp createdTime;
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "UPDATE_TIMESTAMP", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
