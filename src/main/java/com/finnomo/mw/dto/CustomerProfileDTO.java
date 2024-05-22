package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.UserSubType;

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
public class CustomerProfileDTO {

	private String residentId;

	private String residentIdType;

	private String email;

	private String mobile;

	private String alias;

	private String gender;

	private String firstName;

	private String middelName;

	private String lastName;

	private Long dateOfBirth;

	private String customerLanguage;

	private String customerNationality;

	private String userType;

	private String taxAccountNumber;

	private Timestamp amlCheckDateTime;

	private String referenceId;

	private Boolean isEmailVerified;

	private String fatherName;

	private String passPortNum;

	private Long passPortExpiryDate;

	private String customerType;

	private String appLanguage;

	private String qatarVisaNumber;

	private String serviceNumber;

	private String commercialRegistrationNumber;

	private String profession;

	private String expectedIncome;

	private String sponsor;

	private Boolean delinkStatus;

	Timestamp updateTimestamp;

	private UserSubType userSubType;
	
//	private String leavingReason;
//	private Timestamp deregisterTimestamp;

}
