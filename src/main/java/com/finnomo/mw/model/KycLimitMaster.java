package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.util.DateUtility;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_kyc_limit_master")
@Getter
@Setter
@ToString
public class KycLimitMaster implements Serializable {

	private static final long serialVersionUID = -7803657180386952626L;

	
	@EmbeddedId
	private KycLimitEmbeddable id;
	
	@Column(name = "min_txn_amount", nullable = true)
	private Double minTxnAmount;
	
	@Column(name = "max_txn_type_count", nullable = true)
	private Integer maxTxnTypeCount;
	
	@Column(name = "max_txn_amount", nullable = true)
	private Double maxTxnAmount;

	@Column(name = "daily_debit_limit", nullable = true)
	private Double dailyDebitLimit;
	
	@Column(name = "weekly_debit_limit", nullable = true)
	private Double weeklyDebitLimit;
	
	@Column(name = "monthly_debit_limit", nullable = true)
	private Double monthlyDebitLimit;
	
	@Column(name = "daily_credit_limit", nullable = true)
	private Double dailyCreditLimit;
	
	@Column(name = "weekly_credit_limit", nullable = true)
	private Double weeklyCreditLimit;
	
	@Column(name = "monthly_credit_limit", nullable = true)
	private Double monthlyCreditLimit;
	
	@Column(name = "min_wallet_balance_limit", nullable = true)
	private Double minWalletBalanceLimit;
	
	@Column(name = "max_wallet_balance_limit", nullable = true)
	private Double maxWalletBalanceLimit;
	
	@Column(name = "daily_max_total_txn_count", nullable = true)
	private Integer dailyMaxTotalTxnCount;
	
	@Column(name = "daily_max_total_txn_amount", nullable = true)
	private Double dailyMaxTotalTxnAmount;
	
	@Column(name = "daily_total_debit_limit", nullable = true)
	private Double dailyTotalDebitLimit;
	
	@Column(name = "weekly_total_debit_limit", nullable = true)
	private Double weeklyTotalDebitLimit;
	
	@Column(name = "monthly_total_debit_limit", nullable = true)
	private Double monthlyTotalDebitLimit;
	
	@Column(name = "daily_total_credit_limit", nullable = true)
	private Double dailyTotalCreditLimit;
	
	@Column(name = "weekly_total_credit_limit", nullable = true)
	private Double weeklyTotalCreditLimit;
	
	@Column(name = "monthly_total_credit_limit", nullable = true)
	private Double monthlyTotalCreditLimit;
	
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "TIMESTAMP DEFAULT SYSTIMESTAMP")
	@Getter(AccessLevel.NONE)
	Timestamp updateTimestamp;
	
	@Column(name = "agent_id")
	private Long agentId;
	
	@CreationTimestamp
	@Column(name = "created_timestamp")
	@Getter(AccessLevel.NONE)
	Timestamp createdTimestamp;

	public Long getUpdateTimestamp() {
		return DateUtility.getLongFromTimestamp(updateTimestamp);
	}
	
	
}
