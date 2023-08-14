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
import org.springframework.core.annotation.Order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.BankServiceName;
import com.finnomo.mw.enums.BankVendorName;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TransactionType;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_rest_config")
@Setter
@Getter
@ToString
public class RestServiceConfig implements Serializable{

	private static final long serialVersionUID = -2622511087564859573L;
	/**
	 * 
	 */

	@JsonIgnore
	@Id
    @Column(name = "config_id", nullable = false, unique = true)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "config_id_Sequence")
	@SequenceGenerator(name = "config_id_Sequence", sequenceName = "ID_SEQ_CONFIG")
    private Long configId;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "service_name", nullable = false, unique = true)
	private BankServiceName serviceName;

	@Enumerated(EnumType.STRING)
	@Column(name = "channel", nullable = false)
	private Channel channel;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "trsanction_type", nullable = false)
	private TransactionType trsanctionType;

	@Column(name = "corporate_code", nullable = false)
	private String corporateCode;
	
	@Column(name = "is_encrypted", nullable = false)
	private boolean isEncrypted;
	
	@Column(name = "service_uri", nullable = false)	
	private String serviceURI;
	
	@Column(name = "service_vendor", nullable = false)	
	@Enumerated(EnumType.STRING)
	private BankVendorName serviceVendor;
	
	@Column(name = "user_name", nullable = false)	
	private String userName;
	
	@Column(name = "password", nullable = false)	
	private String password;
	
	@Column(name = "escrow_account", nullable = true)	
	private String escrowAccount;
	
	@Column(name = "commision_account", nullable = true)	
	private String commisionAccount;
	
	@Column(name = "prefunded_account", nullable = true)	
	private String prefundedAccount;

	@Column(name = "imt_account", nullable = true)	
	private String imtAccount;

	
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