package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QRCodeAttributes {

	private QRCodeTag payloadFormatIndicator;
	private QRCodeTag pointOfInitiationMethod;
	private QRCodeTag merchantId;
	private MerchantTxnIdentifier merchantTxnIdentifier;
	private PersonalIdentifier personalIdentifier;
	private QRCodeTag filler;
	private QRCodeTag merchantCategoryCode;
	private QRCodeTag transactionCurrencyCode;
	private QRCodeTag transactionAmount;
	private QRCodeTag tipOrConvenienceIndicator;
	private QRCodeTag valueOfConvenienceFeeFixed;
	private QRCodeTag valueOfConvenienceFeePercentage;
	private QRCodeTag countryCode;
	private QRCodeTag merchantNameOrBeneficiaryName;
	private QRCodeTag merchantCity;
	private QRCodeTag postalCode;
	private AdditionalDataField additionalDataField;
	private QRCodeTag crc;
	private Long qrCodeId;

	public String getTLVString() {
		StringBuilder tLVString=new StringBuilder();
		tLVString.append(payloadFormatIndicator!=null? payloadFormatIndicator.getTLVString():"");
		tLVString.append(pointOfInitiationMethod!=null? pointOfInitiationMethod.getTLVString():"");
		tLVString.append(merchantId!=null? merchantId.getTLVString():"");
		tLVString.append(merchantTxnIdentifier!=null?merchantTxnIdentifier.getTLVString():"");
		tLVString.append(personalIdentifier!=null?personalIdentifier.getTLVString():"");
		tLVString.append(filler!=null?filler.getTLVString():"");
		tLVString.append(merchantCategoryCode!=null?merchantCategoryCode.getTLVString():"");
		tLVString.append(transactionCurrencyCode!=null?transactionCurrencyCode.getTLVString():"");
		tLVString.append(transactionAmount!=null?transactionAmount.getTLVString():"");
		tLVString.append(tipOrConvenienceIndicator!=null?tipOrConvenienceIndicator.getTLVString():"");
		tLVString.append(valueOfConvenienceFeeFixed!=null?valueOfConvenienceFeeFixed.getTLVString():"");
		tLVString.append(valueOfConvenienceFeePercentage!=null?valueOfConvenienceFeePercentage.getTLVString():"");
		tLVString.append(countryCode!=null?countryCode.getTLVString():"");
		tLVString.append(merchantNameOrBeneficiaryName!=null?merchantNameOrBeneficiaryName.getTLVString():"");
		tLVString.append(merchantCity!=null?merchantCity.getTLVString():"");
		tLVString.append(postalCode!=null?postalCode.getTLVString():"");
		tLVString.append(additionalDataField!=null?additionalDataField.getTLVString():"");
		//  tLVString.append(crc!=null?crc.getTLVString():"");

		return tLVString.toString();
	}
}
