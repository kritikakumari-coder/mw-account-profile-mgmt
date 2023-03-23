package com.finnomo.mw.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CustomerPartyConstants {
	public static final String SUCCESS = "0000";
	public static final String TYPE_PATH = "/CustomerPartyVBO/Parts/Identifications/Identification/Type";
	public static final String ID_PATH = "/CustomerPartyVBO/Parts/Identifications/Identification/ID";
	public static final String CHARGING_ALGO_TYPE = "Bearer";
	public static final String AUTHORIZATION = "Authorization";
	public static final String FAIL_REASON_CODE = "5000";
	public static final String FAIL_REASON_DESCRIPTION = "Something went wrong";
}