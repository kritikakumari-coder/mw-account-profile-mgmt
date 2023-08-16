package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QRCodeTag {

	public QRCodeTag(String tagName, String tagIdentifier, Integer length) {
		super();
		this.tagName = tagName;
		this.tagIdentifier = tagIdentifier;
		this.length = length;
	}
	private String tagName;
	private String tagIdentifier;
	private Integer length;
	private String  value;

	public String getTLVString() {

		if(this.value==null)
			return "";

		if(this.value.length()<10)
			return tagIdentifier  +"0"+ this.value.length() + value ;
		else
			return tagIdentifier  + this.value.length() + value ;
	}
}
