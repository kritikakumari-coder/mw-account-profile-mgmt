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

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_customer_operation_logging")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class CustomerOperationLogging {

	public enum OperationType {
		RESET_PASSCODE, DEVICE_CHANGE, FORGOT_PASSCODE, LOGIN_ATTEMPT, ONLINE_VERIFICATION, KYC_UPDATE, KYC_EXTEND,
		KYC_UPGRADE, KYC_RESUBMIT, REJECTED_KYC_RESUBMIT
	}

	public enum OperationStatus {
		SUCCESS, FAILURE
	}

	@Id
	@Column(name = "customer_operation_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long customerOperationId;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	@Column(name = "mobile", nullable = false)
	private String mobile;

	@Enumerated(EnumType.STRING)
	@Column(name = "operaton_type")
	private OperationType operationType;

	@Column(name = "device_type")
	private String deviceType;

	@Column(name = "version")
	private String version;

	@Column(name = "device_id")
	private String deviceId;

	@Column(name = "language")
	private String language;

	@Column(name = "channel")
	private String channel;

	@Column(name = "request_ip")
	private String requestIp;

	@Column(name = "location")
	private String location;

	@Enumerated(EnumType.STRING)
	@Column(name = "operation_status")
	private OperationStatus operationStatus;

	@CreationTimestamp
	@Column(name = "activity_datetime")
	private Timestamp activityDateTime;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp")
	Timestamp updateTimestamp;
}
