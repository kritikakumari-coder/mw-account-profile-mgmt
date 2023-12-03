package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.CardActivationStatus;
import com.finnomo.mw.enums.CardStatus;
import com.finnomo.mw.enums.WpsCardType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "wps_card_details")
@SuperBuilder
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WpsCardDetailsModel implements Serializable {

	private static final long serialVersionUID = -32088520399588401L;

	@Id
	@Column(name = "id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "WPS_CARD_DETAILS_SEQ")
	@SequenceGenerator(name = "WPS_CARD_DETAILS_SEQ", sequenceName = "WPS_CARD_DETAILS_SEQ", allocationSize = 1)
	private Long id;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;
	
	@Column(name = "kit_no")
	private String kitNo;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "card_type", nullable = false)
	private WpsCardType cardType;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private CardStatus status;
	
	@Column(name = "masked_card_no")
	private String maskedCardNo;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "activation_status")
	private CardActivationStatus activationStatus; 
	
	@OneToOne(cascade = CascadeType.ALL,fetch = FetchType.EAGER,orphanRemoval = true)
    @JoinColumn(name = "customer_id", referencedColumnName = "customer_id", insertable = false, updatable = false)
    CustomerProfile customerProfile;
	
	@Column(name = "tenant")
	private String tenant;
	
	@Column(name = "mobile_no")
	private String mobileNo;
	
	@Column(name = "error_desc")
	private String errorDesc;
	
	@Column(name = "txn_date_time")
	private Timestamp txnDateTime;
	
	@Column(name = "txn_status")
	private String txnStatus;
	
	@Column(name = "created_by")
	private String createdBy;

	@Column(name = "updated_by")
	private String updatedBy;

	@CreationTimestamp
	@Column(name = "creation_timestamp")
	private Timestamp creationTimestamp;

	@UpdateTimestamp
	@Column(name = "updated_timestamp")
	private Timestamp updatedTimstamp;
	@Column(name = "request_id")
	private String requestId;
	@Column(name = "request_date_time")
	private Timestamp requestDateTime; // change to timestamp
	@Column(name = "request_status")
	private String requestStatus;
	@Column(name = "status_desc")
	private String statusDesc;
	@Column(name = "store_id")
	private String storeId;
	@Column(name = "mm_txn_id")
	private String mmTxnId;
	@Column(name = "mm_card_enabling_date_time")
	private Timestamp mmCardEnablingDateTime;
	@Column(name = "card_delivery_address")
	private String cardDeliveryAddress;
	@Column(name = "is_sdk_unlocked")
	private Boolean isSdkUnlocked = false;
}
