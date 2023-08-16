package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalDataField  extends QRCodeTag{
	
	public AdditionalDataField(String tagName, String tagIdentifier, Integer length) {
		super(tagName, tagIdentifier, length);
		 
	}
	private QRCodeTag terminalId;
	private QRCodeTag groupMerchId;
	private QRCodeTag consumerId;
	private QRCodeTag filler;
	private QRCodeTag invoiceNo;
}
