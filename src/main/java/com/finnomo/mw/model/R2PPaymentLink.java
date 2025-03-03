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
@Table(name = "MW_R2P_PAYMENT_LINK")
public class R2PPaymentLink {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	@Column(name = "id")
	private Long id;
	@Column(name = "REQUESTER_ID")
	private String requesterId; //requester
	@Column(name = "REQUESTEE_ID")
	private Long requesteeId;
	@Column(name = "PAYMENT_LINK")
	private String paymentLink;
	@Column(name = "SHORT_PAYMENT_LINK")
	private String shortPaymentLink;
	@Column(name = "PAYMENT_UNIQUE_CODE")
	private String paymentUniqueCode;
	@Column(name = "LINK_URL_UNIQUE_CODE")
	private String linkUrlUniqueCode;
	@Column(name = "AMOUNT")
	private Double amount;
	@Column(name = "AGENT_COMMENT")
	private String agentComment;
	@Column(name = "REQUEST_METHOD")
	private String requestMethod;
	@Column(name = "API_NAME")
	private String apiName;
	@Column(name = "IS_FAVOURITE")
	private Boolean isFavourite;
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
	@Column(name = "REQUEST_BODY")
	private String requestBody;
	@Column(name = "EXPIRED")
	private Boolean expired;

}
