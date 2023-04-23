package com.finnomo.mw.dto;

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

	//public String residentId;
	//public String residentIdType;
	//public String gender;

	public String fullName;
	public String additionalName;
	public String fatherName;
	public String mobile;
	public String email;

	public Boolean currentAddress;
	public Boolean permanentAddress;

	public String countryOfBirth;
	public String countryOfResidence;
	public String placeOfBirth;
	public String sourceOfFunds;
	public String customerNationality;
	public Long dateOfBirth;
	public String countryOfStudy;
	public String profession;
	public String expectedIncome;
	public String sponsor;

}
