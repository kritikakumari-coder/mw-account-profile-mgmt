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
public class MerchantTxnIdentifier extends QRCodeTag{
	
	public MerchantTxnIdentifier(String tagName, String tagIdentifier, Integer length) {
		super(tagName, tagIdentifier, length);
		 
	}
	private QRCodeTag reserved;
	private QRCodeTag merchantIdentifier;
	private QRCodeTag aliasName;
	private QRCodeTag merchantRef;
}
