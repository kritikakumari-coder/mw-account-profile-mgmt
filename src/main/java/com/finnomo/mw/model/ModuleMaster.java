package com.finnomo.mw.model;

import java.sql.Timestamp;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mw_module_master")
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class ModuleMaster {

	@SuppressWarnings("unused")
	private static final long serialVersionUID = -7563944282102074417L;

	public enum ModuleName {
		P2P, REGISTRATION, OTP, RE_SUBMIT_KYC, DE_REGISTER, LOCALBANKTRANSFER, BANK_CASHOUT, REMITTANCE,
		CUSTOMER_CASHIN, CUSTOMER_CASHOUT, STORE_CASHOUT, STORE_CASHIN, ADD_MONEY, VALIDATE_CUSTOMER_DEVICE,
		LOCAL_BANK_BENEFICIARY, IMT_BENEFICIARY, FORGOT_PASSWORD, VERIFY_PASSCODE, ADD_MONEY_CALLBACK,
		BANK_CASHOUT_BENEFICIARY, ONLINE_VERIFICATION, RFI, RESUBMIT_REJECTED_KYC, PROFILE_UPDATE, CLAIM_ACCOUNT,
		MOBILE_UPDATE_BO, UNSETTLEDWALLET_CASHOUT, DELINK_ACCOUNT, GOVT_BANK_TRANSFER, PERIODIC_REJECTED_CASHOUT,
		ORGANIZATION, STORE_SIGNUP, STORE_DELETE, STORE_UPDATE, STORE_ACTIVATE_DEACTIVATE, ATM_CASHIN, ATM_CASHOUT,
		RECHARGE_PREPAID, RECHARGE_POSTPAID, SETTLEMENT, SMALL_SHOP_REGISTRATION, P2P_OUTWARD_TRANSFER, P2M,
		P2M_OUTWARD_TRANSFER, ADD_MONEY_CREDIT_CARD, MERCHANT_TO_MERCHANT, SSM_CUSTOMER_CASHIN, ORGANIZATION_UPDATE,
		ORGANIZATION_BANK_ACCOUNT_UPDATE, RESUBMIT_REJECTED_ORG_KYC, M2B, P2P_NONREG, P2P_NONREG_REVERSAL, P2P_REG,
		UTILITY_KARAWA;
	}

	@Id
	@Column(name = "module_master_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long moduleMasterId;

	@Enumerated(EnumType.STRING)
	@Column(name = "module_name")
	private ModuleName moduleName;

	@JsonIgnore
	@OneToMany(mappedBy = "module", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<ModuleStepMaster> moduleSteps;

	@Column(name = "is_disabled", nullable = false)
	private Boolean isDisabled;

	@Column(name = "is_auto_disabled", nullable = false)
	private Boolean isAutoDisabled;

	@Column(name = "auto_disabled_date_time")
	private Timestamp autoDisabledTimestamp;

	@Column(name = "disabled_date_time")
	private Timestamp disabledTimestamp;

	@UpdateTimestamp
	@Column(name = "updated_date_time")
	private Timestamp updatedTimestamp;

}
