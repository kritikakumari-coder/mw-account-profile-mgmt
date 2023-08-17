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
}
