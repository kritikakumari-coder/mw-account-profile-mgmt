package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PersonalIdentifier extends QRCodeTag{
	
	public PersonalIdentifier(String tagName, String tagIdentifier, Integer length) {
		super(tagName, tagIdentifier, length);
	}
	private QRCodeTag reserved;
	private QRCodeTag mobileNumber;
	private QRCodeTag aliasName;
	private QRCodeTag idNumber;
	private QRCodeTag nameOnID;
	private QRCodeTag dateOfBirth;
	private QRCodeTag iDExpiry;
	
	public String getTLVString() {
		StringBuilder tLVString=new StringBuilder();
		tLVString.append(reserved!=null?reserved.getTLVString():"");
		tLVString.append(mobileNumber!=null?mobileNumber.getTLVString():"");
		tLVString.append(aliasName!=null?aliasName.getTLVString():"");
		tLVString.append(idNumber!=null?idNumber.getTLVString():"");
		tLVString.append(nameOnID!=null?nameOnID.getTLVString():"");
		tLVString.append(dateOfBirth!=null?dateOfBirth.getTLVString():"");
		tLVString.append(iDExpiry!=null?iDExpiry.getTLVString():"");
		String tempString=tLVString.toString();
		int tLVlength=tempString.length();
		if(tLVlength<10)
			return super.getTagIdentifier()+"0"+tLVlength+tempString;

		return super.getTagIdentifier()+tLVlength+tempString;
	}
}
