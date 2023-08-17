package com.finnomo.mw.constants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.finnomo.mw.dto.QRCodeTag;

public class MerchantTxnIdentifierConstants {
	
	public static final String RESERVED = "00";
	public static final String MERCHANT_IDENTIFIER = "01";
	public static final String ALIAS_NAME = "02";
	public static final String MERCHANT_REF = "03";

	private static   Map<String, QRCodeTag> map = new HashMap<>();
	static {
		map.put(RESERVED, new QRCodeTag("reserved", RESERVED, 10));
		map.put(MERCHANT_IDENTIFIER,new QRCodeTag("merchantIdentifier", MERCHANT_IDENTIFIER, 16));
		map.put(ALIAS_NAME, new QRCodeTag("aliasName", ALIAS_NAME, 25));
		map.put(MERCHANT_REF, new QRCodeTag("merchantRef", MERCHANT_REF, 30));
	}
	
	public static Map<String, QRCodeTag> getMerchantTxnIdentifierConstantsMap() {
		return Collections.unmodifiableMap(map);
	}
}
