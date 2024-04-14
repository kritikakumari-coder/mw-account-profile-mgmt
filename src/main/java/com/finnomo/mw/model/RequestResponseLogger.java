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
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.NotificationChannels;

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
@Table(name = "mw_request_response_logger")
public class RequestResponseLogger {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ_SOAP")
	@Column(name = "id")
	private Long id;

	@Column(name = "request_id")
	private String requestId;

	@Column(name = "service_type")
	private String serviceType;

	@Column(name = "customer_id")
	private Long customerId;

	@Column(name = "agent_id")
	private Long agentId;

	@CreationTimestamp
	@Column(name = "request_date_time", updatable =  false)
	private Timestamp requestDateTime;

	@UpdateTimestamp
	@Column(name = "response_date_time")
	private Timestamp responseDateTime;

	@Enumerated(EnumType.STRING)
	@Column(name = "api_name")
	private ActionType apiType;

	@Column(name = "api_url")
	private String apiURL;

	@Column(name = "request_body")
	private String requestBody;

	@Column(name = "response_body")
	private String responseBody;

	@Column(name = "response_code")
	private String responseCode;

	@Column(name = "response_message")
	private String responseMessage;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;

	@Column(name = "channel")
	private String channel;

	@Column(name = "message_id")
	private String messageId;

	@Column(name = "response_Id")
	private String responseId;

	@Column(name = "response_Type")
	private String responseType;

	@Column(name = "original_message_id")
	private String originalMessageId;

	@Column(name = "original_message_type")
	private String originalMessageType;

	@Column(name = "is_success", nullable = false, columnDefinition = "NUMBER(1, 0) DEFAULT 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isSuccess;

	@Column(name = "failed_attempts")
	private Long failedAttempts;

	@Column(name = "is_permanently_rejected", columnDefinition = "NUMBER(1, 0) DEFAULT 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isPermanentlyRejected;

	@Column(name = "attachment_resources_path")
	private String attachmentResourcesPath;

	@Column(name = "email_subject")
	private String emailSubject;

	@Enumerated(EnumType.STRING)
	@Column(name = "notificationChannel")
	private NotificationChannels notificationChannel;

	@Column(name = "notification_to")
	private String notificationTo;

	@Column(name = "email_from")
	private String emailFrom;

	@Column(name = "client_id")
	private String clientId;

	@Column(name = "participant_id")
	private String participantId;

	@Column(name = "request_type")
	private String requestType;

	@Column(name = "txn_id")
	private String txnId;

	@Column(name = "device_identifier")
	private String deviceIdentifier;

	@Column(name = "request_ip")
	private String requestIp;

	@Column(name = "corelation_id")
	private String corelationId;

}
