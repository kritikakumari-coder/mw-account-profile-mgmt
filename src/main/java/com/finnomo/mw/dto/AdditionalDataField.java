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
	
	@Override
	public String getTLVString() {
		StringBuilder tLVString=new StringBuilder();
		tLVString.append(terminalId!=null?terminalId.getTLVString():"");
		tLVString.append(groupMerchId!=null?groupMerchId.getTLVString():"");
		tLVString.append(consumerId!=null?consumerId.getTLVString():"");
		tLVString.append(filler!=null?filler.getTLVString():"");
		tLVString.append(invoiceNo!=null?invoiceNo.getTLVString():"");
		String tempString=tLVString.toString();
		int tLVlength=tempString.length();
		if(tLVlength<10)
			return super.getTagIdentifier()+"0"+tLVlength+tempString;

		return super.getTagIdentifier()+tLVlength+tempString;
	}
}
