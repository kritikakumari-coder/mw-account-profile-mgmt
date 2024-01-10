package com.finnomo.mw.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MWWebCallUrls {

	public static final String FETCH_WPS_CARD_DETAILS = "/fetch/wpsCardDetails/";
	
	public static final String FETCH_DEBIT_CARD_QR_CODE = "/fetch/parseDebitCardQrCode/";
}
