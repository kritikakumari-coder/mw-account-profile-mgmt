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
	
	public String getTLVString() {
		 StringBuilder tLVString=new StringBuilder();
		     tLVString.append(reserved!=null?reserved.getTLVString():"");
		     tLVString.append(merchantIdentifier!=null?merchantIdentifier.getTLVString():"");
		     tLVString.append(aliasName!=null?aliasName.getTLVString():"");
		     tLVString.append(merchantRef!=null?merchantRef.getTLVString():"");
		     
		     String tempString=tLVString.toString();
		     int tLVlength=tempString.length();
		     if(tLVlength<10)
		    	 return super.getTagIdentifier()+"0"+tLVlength+tempString;
		     
		     return super.getTagIdentifier()+tLVlength+tempString;
	}
}
