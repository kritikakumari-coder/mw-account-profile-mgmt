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
import com.finnomo.mw.enums.BankVendorName;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mw_api_config")
public class ApiConfig {

	@JsonIgnore
	@Id
	@Column(name = "ID", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "config_id_Sequence")
	@SequenceGenerator(name = "config_id_Sequence", sequenceName = "ID_SEQ_CONFIG")
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "channel")
	private Channel channel;

	@Column(name = "url")
	private String url;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private ActionType type;

	@Column(name = "module")
	private String module;

	@Column(name = "is_active", columnDefinition = "NUMBER(2,0) default 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isActive;

	@Column(name = "ROUTE_KEY")
	private String routeKey;

	@Column(name = "SOURCE_SYSTEM")
	private String sourceSystem;

	@Column(name = "CAMPAIGN_NAME")
	private String campaignName;

	@Column(name = "CLIENT_ID")
	private String clientId;

	@Column(name = "PASSWORD")
	private String password;

	@Column(name = "USERNAME")
	private String username;

	@Column(name = "escrow_account", nullable = true)
	private String escrowAccount;

	@Column(name = "commision_account", nullable = true)
	private String commisionAccount;

	@Column(name = "prefunded_account", nullable = true)
	private String prefundedAccount;

	@Column(name = "imt_account", nullable = true)
	private String imtAccount;

	@Column(name = "corporate_code")
	private String corporateCode;

	@Column(name = "service_vendor")
	@Enumerated(EnumType.STRING)
	private BankVendorName serviceVendor;

	@Enumerated(EnumType.STRING)
	@Column(name = "transaction_type")
	private TransactionType transactionType;

	@JsonIgnore
	@CreationTimestamp
	@Column(name = "creation_Date_Time")
	private Timestamp creationDateTime;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_Timestamp")
	private Timestamp updateTimestamp;

	@Column(name = "is_encrypted")
	private boolean isEncrypted;

}