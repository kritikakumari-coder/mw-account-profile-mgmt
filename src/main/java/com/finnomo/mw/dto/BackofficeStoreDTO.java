package com.finnomo.mw.dto;

import com.finnomo.mw.enums.UserSubType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class BackofficeStoreDTO {

	private String id;
	private String idNo;
	private String emailId;
	private String msisdn;
	private String name;
	private String organisationId;
	private String location;
	private String postalCd;
	private String latitude;
	private String longitude;
	private String mode;
	private String poBox;
	private String buildingNumber;
	private String level;
	private UserSubType type;
	private String unitNumber;
	private String zoneNumber;
	private String streetNumber;
	
	
}
