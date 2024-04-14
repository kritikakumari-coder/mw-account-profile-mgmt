package com.finnomo.mw.constants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.finnomo.mw.dto.QRCodeTag;

public class PersonalIdentifierContants {
	
	public static final String RESERVED = "00";
	public static final String MOBILE_NO = "01";
	public static final String ALIAS_NAME = "02";
	public static final String ID_NUMBER = "03";
	public static final String NAME_ON_ID = "04";
	public static final String DATE_OF_BIRTH = "05";
	public static final String ID_EXPIRY = "06";
	
	
	private static  Map<String, QRCodeTag> map=new HashMap<>();
	static {
		map.put(RESERVED, new QRCodeTag("reserved",RESERVED,10));
		map.put(MOBILE_NO, new QRCodeTag("mobileNumber",MOBILE_NO,10));
		map.put(ALIAS_NAME, new QRCodeTag("aliasName",ALIAS_NAME,25));
		map.put(ID_NUMBER, new QRCodeTag("idNumber",ID_NUMBER,10));
		map.put(NAME_ON_ID, new QRCodeTag("nameOnID",NAME_ON_ID,30));
		map.put(DATE_OF_BIRTH, new QRCodeTag("dateOfBirth",DATE_OF_BIRTH,8));
		map.put(ID_EXPIRY, new QRCodeTag("iDExpiry",ID_EXPIRY,8));
	}

	public static Map<String, QRCodeTag> getPersonalIdentifierContantsMap() {
		return Collections.unmodifiableMap(map);
	}

}
