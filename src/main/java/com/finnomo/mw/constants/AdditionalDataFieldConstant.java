package com.finnomo.mw.constants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.finnomo.mw.dto.QRCodeTag;

public class AdditionalDataFieldConstant {

	
	public static final String TERMINAL_ID = "00";
	public static final String GROUP_MERCHANT_ID = "01";
	public static final String CUSTOMER_ID = "02";
	public static final String FILLER = "03";
	public static final String INVOICE_NO = "04";
	private static Map<String, QRCodeTag> map=new HashMap<>();
	static {
		map.put(TERMINAL_ID, new QRCodeTag("terminalId", TERMINAL_ID, 16));
		map.put(GROUP_MERCHANT_ID, new QRCodeTag("groupMerchId", GROUP_MERCHANT_ID, 16));
		map.put(CUSTOMER_ID, new QRCodeTag("consumerId", CUSTOMER_ID, 16));
		map.put(FILLER, new QRCodeTag("filler", FILLER, 30));
		map.put(INVOICE_NO, new QRCodeTag("invoiceNo", INVOICE_NO, 20));
	}
	
	public static Map<String, QRCodeTag> getAdditionalDataFieldConstantsMap() {
		return Collections.unmodifiableMap(map);
	}
}