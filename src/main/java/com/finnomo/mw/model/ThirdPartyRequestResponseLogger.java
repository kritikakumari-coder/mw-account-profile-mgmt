package com.finnomo.mw.model;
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
@Table(name = "MW_REQUEST_RESPONSE_LOGGER")
public class ThirdPartyRequestResponseLogger {

	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ_SOAP")
	@Column(name = "id")
	private Long id;

	
	@Column(name="request_id")
	private Long requestId;

	@Column(name="corelation_id")
	private String corelationId;
	
	@Column(name="txn_id")
	private String txnId;
	
	@Column(name = "service_type")
	private String serviceType;
 
	@Column(name = "customer_id")
	private Long customerId;

	@Column(name = "request_ip")
	private String requestIp;

	@CreationTimestamp
	@Column(name = "request_date_time", updatable =  false)
	private Timestamp requestDateTime;

	@UpdateTimestamp
	@Column(name = "response_date_time")
	private Timestamp responseDateTime;
	
	@Column(name = "api_name")
	private String apiName;
	
	@Column(name = "api_url")
	private String apiURL;
	
	@Column(name = "channel")
	private String channel;

	@Column(name = "device_identifier")
	private String deviceIdentifier;

	@Column(name = "request_body", columnDefinition = "CLOB")
	private String requestBody;
	
	@Column(name = "response_body", columnDefinition = "CLOB")
	private String responseBody;
	
	@Column(name = "response_code")
	private String responseCode;

	@Column(name = "response_message")
	private String responseMessage;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;



}