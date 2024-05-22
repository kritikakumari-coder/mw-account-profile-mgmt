package com.finnomo.mw.dto;

import java.sql.Date;
import java.sql.Timestamp;

import org.apache.commons.lang3.StringUtils;

import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile.CustomerType;

import lombok.Getter;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
public class CustomerProfileApp {

	private Long customerId;
	private String residentId;
	private ResidentIdType residentIdType;
	private String email;
	private String mobile;
	private String gender;
	private String firstName;
	private String middelName;
	private String lastName;
	private Date dateOfBirth;
	private String customerNationality;
	private UserType userType;
	private Boolean isEmailVerified;
	private Boolean isNotificationEnabled;
	private String fatherName;
	private String passPortNum;
	private String countryOfBirth;
	private String placeOfBirth;
	private String sourceOfFunds;
	private String sourceOfFundCode;
	private Date passPortExpiryDate;
	private CustomerType customerType;
	private String appLanguage;
	private String qatarVisaNumber;
	private Date qatarVisaExpiryDate;
	private UserSubType userSubType;
	private String agentCode;
	private String countryOfStudy;
	private String profession;
	private String sponsor;
	private String countryOfResidence;
	private String expectedIncome;
	private String additionalName;
	private Boolean isTxnEmailNotificationEnabled;
	private Boolean isBiometricPopUp;
//	private String leavingReason;
//	private Timestamp deregisterTimestamp;
	
	public String getFullName() {
		return this.firstName + (!StringUtils.isBlank(this.middelName) ? " " + this.middelName : "")
				+ (!StringUtils.isBlank(this.lastName) ? " " + this.lastName : "");
	}

}
