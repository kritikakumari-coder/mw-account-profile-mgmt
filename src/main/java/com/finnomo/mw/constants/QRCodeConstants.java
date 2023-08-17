package com.finnomo.mw.constants;

import java.util.HashMap;
import java.util.Map;

import com.finnomo.mw.dto.AdditionalDataField;
import com.finnomo.mw.dto.MerchantTxnIdentifier;
import com.finnomo.mw.dto.PersonalIdentifier;
import com.finnomo.mw.dto.QRCodeTag;


public class QRCodeConstants {
	public static final String PAYLOAD_FORMAT_INDICATOR = "00";
	public static final String POINT_OF_INITIATION_METHOD = "01";
	public static final String MERCHANT_ID = "08";
	public static final String MERCHANT_TXN_IDENTIFIER = "26";
	public static final String PERSONAL_IDENTIFIER = "27";
	public static final String FILLER = "28";
	public static final String MERCHANT_CATEGORY_CODE = "52";
	public static final String TRANSACTION_CURRENCY_CODE = "53";
	public static final String TRANSACTION_AMOUNT = "54";
	public static final String TIP_OR_CONVIENCE_INDICATOR = "55";
	public static final String VALUE_OF_CONVIENCE_FEE_FIXED = "56";
	public static final String VALUE_OF_CONVIENCE_FEE_PERCENTAGE = "57";
	public static final String COUNTRY_CODE = "58";
	public static final String MERCHANT_NAME_OR_BENEFICIARY_NAME = "59";
	public static final String MERCHANT_CITY = "60";
	public static final String POSTAL_CODE = "61";
	public static final String ADDITIONAL_DATA_FIELD = "62";
	public static final String CRC = "63";
	
	public static final Integer IDNUM_TAG_LENGTH = 10;
	public static final Integer NAMEONID_TAG_LENGTH = 25;
	public static final Integer DOB_EXPIRY_LENGTH = 8;
	
	public static final Integer  MERCHANT_NAME_OR_BENEFICIARY_NAME_LENGTH=20;





	public static Map<String, QRCodeTag> getQRCodeConstantsMap() {
		
		Map<String, QRCodeTag> qrCodeTagMap=new HashMap<>();
		qrCodeTagMap.put(PAYLOAD_FORMAT_INDICATOR, new QRCodeTag("payloadFormatIndicator",PAYLOAD_FORMAT_INDICATOR,2));
		qrCodeTagMap.put(POINT_OF_INITIATION_METHOD, new QRCodeTag("pointOfInitiationMethod",POINT_OF_INITIATION_METHOD,2));
		qrCodeTagMap.put(MERCHANT_ID, new QRCodeTag("merchantId",MERCHANT_ID,50));
		qrCodeTagMap.put(MERCHANT_TXN_IDENTIFIER, new MerchantTxnIdentifier("merchantTxnIdentifier",MERCHANT_TXN_IDENTIFIER,null));
		qrCodeTagMap.put(PERSONAL_IDENTIFIER, new PersonalIdentifier("personalIdentifier",PERSONAL_IDENTIFIER,null));
		qrCodeTagMap.put(FILLER, new QRCodeTag("filler",FILLER,50));
		qrCodeTagMap.put(MERCHANT_CATEGORY_CODE, new QRCodeTag("merchantCategoryCode",MERCHANT_CATEGORY_CODE,04));
		qrCodeTagMap.put(TRANSACTION_CURRENCY_CODE, new QRCodeTag("transactionCurrencyCode",TRANSACTION_CURRENCY_CODE,03));
		qrCodeTagMap.put(TRANSACTION_AMOUNT, new QRCodeTag("transactionAmount",TRANSACTION_AMOUNT,13));
		qrCodeTagMap.put(TIP_OR_CONVIENCE_INDICATOR, new QRCodeTag("tipOrConvenienceIndicator",TIP_OR_CONVIENCE_INDICATOR,02));
		qrCodeTagMap.put(VALUE_OF_CONVIENCE_FEE_FIXED, new QRCodeTag("valueOfConvenienceFeeFixed",VALUE_OF_CONVIENCE_FEE_FIXED,13));
		qrCodeTagMap.put(VALUE_OF_CONVIENCE_FEE_PERCENTAGE, new QRCodeTag("valueOfConvenienceFeePercentage",VALUE_OF_CONVIENCE_FEE_PERCENTAGE,05));
		qrCodeTagMap.put(COUNTRY_CODE, new QRCodeTag("countryCode",COUNTRY_CODE,02));
		qrCodeTagMap.put(MERCHANT_NAME_OR_BENEFICIARY_NAME, new QRCodeTag("merchantNameOrBeneficiaryName",MERCHANT_NAME_OR_BENEFICIARY_NAME,20));
		qrCodeTagMap.put(MERCHANT_CITY, new QRCodeTag("merchantCity",MERCHANT_CITY,15));
		qrCodeTagMap.put(POSTAL_CODE, new QRCodeTag("postalCode",POSTAL_CODE,null));
		qrCodeTagMap.put(ADDITIONAL_DATA_FIELD, new AdditionalDataField("additionalDataField",ADDITIONAL_DATA_FIELD,null));
		qrCodeTagMap.put(CRC, new QRCodeTag("crc",CRC,4));
		return qrCodeTagMap;
	}
}
