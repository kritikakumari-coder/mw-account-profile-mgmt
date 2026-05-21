package com.finnomo.mw.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_lock_status_mapping")
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class LockStatusMapping implements Serializable{
	
	private static final long serialVersionUID = 3282907588229859469L;
	
	public enum LockStatusType {
		LEAD, ID_EXP_LE_30D, ID_EXP_GR_30D, TEMP_LOCK, PERM_LOCK, DORMIAT, DELINKED, DEREGISTER, AML_PENDING,
		AML_REJECTED, KYC_PENDING, KYC_REJECTED, EXP_LE_30D, EXP_GR_30D, FRD_LOCK, TXN_LOCK, QCB_PENDING, QCB_REJECTED,
		PERM_BLACKLIST, FRD_TXN_LOCK, ORG_WALLET_ACTIVE, CR_EXP_LE_30D, CR_EXP_GR_30D, ORG_DEREGISTRATION, ORG_FRD_LOCK,
		ORG_TEMP_LOCK, ORG_PERM_LOCK, ORG_DORMIAT,
		ORG_TXN_LOCK, ORG_FRD_TXN_LOCK, ORG_PERM_BLACKLIST, ORG_QCB_PENDING, ORG_QCB_REJECTED, ORG_AML_PENDING,
		ORG_AML_REJECTED, ORG_KYC_PENDING, ORG_KYC_REJECTED, STORE_ACTIVE, DELETE_QCB_PENDING, DELETE_QCB_REJECT,
		STATUS_CHANGE, DELETE, PENDING_PASSWORD_RESET, ORG_CR_EXPIRY_ACTIVE, PROV_KYC_PENDING
	}
	
	public enum LockStatusMapType{
		TYPE1, TYPE2, TYPE3, TYPE4, TYPE5, TYPE6, TYPE7, TYPE8, TYPE9, TYPE10, TYPE11, TYPE12, TYPE13, TYPE14, TYPE15,
		TYPE16, TYPE17, TYPE18, TYPE19, TYPE20, TYPE21, TYPE22, TYPE23, TYPE24, TYPE25, TYPE26, TYPE27, TYPE28, TYPE29, TYPE30,
		TYPE31, TYPE32, TYPE33, TYPE34, TYPE35, TYPE36, TYPE47, TYPE48, TYPE49, TYPE50
	}
	
	@Id
	@Column(name = "lock_status_map_id")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_sequence")
	@SequenceGenerator(name = "id_sequence", sequenceName = "ID_SEQ")
	private Long lockStatusMapId;
	
	@Column(name = "status_type")
	@Enumerated(EnumType.STRING)
	private LockStatusMapType typeStatus;
	
	@Column(name = "lock_status_type")
	@Enumerated(EnumType.STRING)
	private LockStatusType lockStatusType;
	
	@Column(name = "lock_description")
	private String lockDescription;
	
	@Column(name = "marked_by")
	private String markedBy;
	
	@Column(name = "login_allowed")
	private String loginAllowed;
	
	@Column(name = "profile_edit_allowed")
	private String profileEditAllowed;
	
	@Column(name = "kyc_type")
	private String kycType;
	
	@Column(name = "account_status")
	private String accountStatus;
	
	@Column(name = "aml_verification_match_name")
	private String amlVerificationMatchName;
	
	@Column(name = "aml_status")
	private String amlStatus;
	
	@Column(name = "transaction_status")
	private String transactionStatus;
	
	@Column(name = "qcb_status")
	private String qcbStatus;
	
	@Column(name = "kyc_status")
	private String kycStatus;
	
	@Column(name = "remarks")
	private String remarks;
	
	@Column(name = "user_Type")
	private String userType; //customer, organization, store, agent
	
}
