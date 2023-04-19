package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.util.DateUtility;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class Agent {

	public enum SignatoryUserType {
		POWER_OF_ATTORNEY, SIGNATORY;
	}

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
	private String rfiFlagSignatory;
	private String rfiOtherNames;
	private String rfiCountryOfBirth;
	private String rfiCountryOfResidence;
	private String rfiCountryOfStudy;
	private String rfiProfession;
	private String amlStatus;
	private SignatoryUserType userType;
	private Timestamp createdTimestamp;
	private Timestamp updatedTimestamp;

	public String getDob() {
		return DateUtility.getTimefromTimestamp(dob, DateUtility.YYYY_MM_DD);
	}

	public String getIdExpiry() {
		return DateUtility.getTimefromTimestamp(idExpiry, DateUtility.YYYY_MM_DD);
	}

	public String getVisaExpiry() {
		return DateUtility.getTimefromTimestamp(visaExpiry, DateUtility.YYYY_MM_DD);
	}

}
