package com.finnomo.mw.enums;

import java.util.Arrays;
import java.util.List;

public enum UserSubType {

	VF_ORGANIZATION, MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT, SELF, LFR_MERCHANT, DIGITAL_PARTNER,
	STORE_CICO, STORE_CICO_ATM, STORE_MERCHANT, EXTERNAL, CICO_MERCHANT, ORGANIZATION, LEAD , ALL,MTO;

	public static List<UserSubType> getOrgSubTypes() {
		return Arrays.asList(VF_ORGANIZATION, MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT,
				LFR_MERCHANT, DIGITAL_PARTNER, SELF, CICO_MERCHANT);
	}

	public static List<UserSubType> getStoreSubTypes() {
		return Arrays.asList(STORE_CICO, STORE_CICO_ATM, STORE_MERCHANT, SELF);
	}

}
