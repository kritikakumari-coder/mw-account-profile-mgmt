package com.finnomo.mw.enums;

/**
 * @author sagar.kalra
 */
public enum UserType {

	CUSTOMER, STORE, ORGANIZATION, AGENT, SIGNATORY, BENEFICIARY, ORG_ADMIN, CUSTOMER_LEAD,TERMINAL;

	public static boolean contains(String s) {
		for (UserType userType : values())
			if (userType.name().equalsIgnoreCase(s))
				return true;
		return false;
	}
}
