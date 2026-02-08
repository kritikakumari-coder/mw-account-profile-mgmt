package com.finnomo.mw.dto;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProfileCompletionDTO {

	//cr549 Changes
	// private String fullName;
	// private String additionalName;
	// private String fatherName;
	private String mobile;
	private String email;

	private Boolean currentAddress;
	private Boolean permanentAddress;

	private String countryOfBirth;
	private String countryOfResidence;
	private String placeOfBirth;
	private String sourceOfFunds;
	private String customerNationality;
	private Date dateOfBirth;
	private String countryOfStudy;
	private String profession;
	private String expectedIncome;
	private String sponsor;

}
