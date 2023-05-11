package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRFIFields {

	public enum RFIField {
		RFI_ADDITIONALNAMES, RFI_ATTACHMENT, RFI_ADDR_ZONENUMBER, RFI_ADDR_STREETNUMBER, RFI_ADDR_BUILDINGNUMBER,
		RFI_ADDR_UNITNUMBER, RFI_ADDR_COUNTRY, RFI_COUNTRYOFSTUDY, RFI_PROFESSION, RFI_SOURCEOFFUND, RFI_PLACEOFBIRTH,
		RFI_PADECLARATION, RFI_OVERSEASBRANCH, RFI_PLACEOF_EST, RFI_DATEOF_EST, RFI_EST_REMARKS, RFI_OTHERNAME,
		RFI_COUNTRYOFBIRTH, RFI_COUNTRYOFRESIDENCE
	}

	@JsonIgnore
	private Long id;
	@JsonIgnore
	private Long customerId;
	private UserType userType;
	private RFIField rfiFieldName;
	private String rfiFieldValue;
	private Boolean isActive;
	@JsonIgnore
	private Timestamp creationDateTime;
	@JsonIgnore
	private Timestamp updateTimestamp;
}
