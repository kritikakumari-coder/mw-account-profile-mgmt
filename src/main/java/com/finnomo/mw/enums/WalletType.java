package com.finnomo.mw.enums;


public enum WalletType {

	CUSTOMER, STORE, ORGANIZATION, MERCHANT, SYSTEM,UNSETTLED;

	public static WalletType getWalletType(UserType userType) {
		
		if (UserType.STORE.equals(userType))
			return WalletType.STORE;
		
		else if (UserType.ORGANIZATION.equals(userType))
			return WalletType.ORGANIZATION;
		
		else
			return WalletType.CUSTOMER;
	}
}
