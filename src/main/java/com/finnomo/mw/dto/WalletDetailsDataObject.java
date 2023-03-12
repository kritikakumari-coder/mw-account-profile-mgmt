package com.finnomo.mw.dto;

import com.finnomo.mw.enums.WalletStatus;
import com.finnomo.mw.enums.WalletType;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class WalletDetailsDataObject {
	
	Double balance;

	Boolean isEnabled;

	WalletType walletType;

	private WalletStatus walletStatus;
}
