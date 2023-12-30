package com.finnomo.mw.model;

import com.finnomo.mw.enums.WalletStatus;
import com.finnomo.mw.enums.WalletType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerWallet extends Wallet {

	private static final long serialVersionUID = -7225418031185347553L;
	private Long id;
	Long customerWalletId;
	Long customerId;
	Boolean isEnabled;
	WalletType walletType;
	private WalletStatus walletStatus;
	private Double holdMoney;

	protected CustomerWallet(CustomerWalletBuillder builder) {
		this.customerId = builder.customerId;
		this.balance = builder.balance;
		this.isEnabled = builder.isEnabled;
		this.walletType = builder.walletType;
		this.walletStatus = builder.walletStatus;
		this.lastDayBalance = builder.lastDayBalance;
		this.lastDayBalanceDateTime = builder.lastMonthBalanceDateTime;
		this.lastMonthBalance = builder.lastMonthBalance;
		this.lastMonthBalanceDateTime = builder.lastMonthBalanceDateTime;
		this.creationTime = builder.creationTime;
		this.lockVersion = 0;
	}

	private Integer lockVersion;
}
