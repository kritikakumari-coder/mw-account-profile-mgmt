package com.finnomo.mw.dto;

import java.sql.Timestamp;
import java.util.List;

import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.CustomerRFIFields.RFIField;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchAgentResponseDto {

	private Long id;
	private String organizationId;
	private String name;
	private ResidentIdType idType;
	private String idNumber;
	private Timestamp idExpiry;
	private String visaNumber;
	private Timestamp visaExpiry;
	private String nationality;
	private Timestamp dob;
	private String attachment;
	private String amlStatus;
	private SignatoryUserType userType;
	private Timestamp createdTimestamp;
	private Timestamp updatedTimestamp;
	private List<RFIField> fields;
	private Boolean isRfiRequired;
	private CustomerAddressDTO currentAddress;
	private CustomerAddressDTO permanentAddress;
	private SearchRFIResponseDto rfiDetails;
	
	private Long authSignId;
	private String lastName;
	private String otherName;
	private String countryOfBirth;
	private String countryOfStudy;
	private String countryOfResidence;
	private String profession;
}
