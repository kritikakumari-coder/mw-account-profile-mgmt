package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.enums.WalletStatus;
import com.finnomo.mw.enums.WalletType;

public class CustomerWalletBuillder {

	Long customerId;
	Boolean isEnabled;
	WalletType walletType;
	WalletStatus walletStatus;
	Double balance;
	Double lastDayBalance;
	Timestamp lastDayBalanceDateTime;
	Double lastMonthBalance;
	Timestamp lastMonthBalanceDateTime;
	Timestamp creationTime;
	Double holdMoney;

	public CustomerWalletBuillder(Long customerId, Boolean isEnabled, WalletType walletType, WalletStatus walletStatus,
			Double balance) {
		this.customerId = customerId;
		this.isEnabled = isEnabled;
		this.walletType = walletType;
		this.walletStatus = walletStatus;
		this.balance = balance;
	}

	public CustomerWalletBuillder setCustomerId(Long customerId) {
		this.customerId = customerId;
		return this;
	}

	public CustomerWalletBuillder setIsEnabled(Boolean isEnabled) {
		this.isEnabled = isEnabled;
		return this;
	}

	public CustomerWalletBuillder setWalletType(WalletType walletType) {
		this.walletType = walletType;
		return this;
	}

	public CustomerWalletBuillder setWalletStatus(WalletStatus walletStatus) {
		this.walletStatus = walletStatus;
		return this;
	}

	public CustomerWalletBuillder setBalance(Double balance) {
		this.balance = balance;
		return this;
	}

	public CustomerWalletBuillder setLastDayBalance(Double lastDayBalance) {
		this.lastDayBalance = lastDayBalance;
		return this;
	}

	public CustomerWalletBuillder setLastDayBalanceDateTime(Timestamp lastDayBalanceDateTime) {
		this.lastDayBalanceDateTime = lastDayBalanceDateTime;
		return this;
	}

	public CustomerWalletBuillder setLastMonthBalance(Double lastMonthBalance) {
		this.lastMonthBalance = lastMonthBalance;
		return this;
	}

	public CustomerWalletBuillder setLastMonthBalanceDateTime(Timestamp lastMonthBalanceDateTime) {
		this.lastMonthBalanceDateTime = lastMonthBalanceDateTime;
		return this;
	}

	public CustomerWalletBuillder setCreationTime(Timestamp creationTime) {
		this.creationTime = creationTime;
		return this;
	}

	public CustomerWallet build() {
		return new CustomerWallet(this);
	}

	public CustomerWalletBuillder setHoldMoney(Double holdMoney) {
		this.holdMoney = holdMoney;
		return this;
	}


}
