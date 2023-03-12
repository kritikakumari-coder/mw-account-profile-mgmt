package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AmlRequestDetails.AmlResponseStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentDetail implements Serializable {

	private static final long serialVersionUID = -7549265453831248834L;

	private Long agentDetailId;
	private Long customerId;
	private String email;
	private String mobile;
	private String agentName;
	private String agentCode;
	private UserType userType;
	private String residentId;
	private Timestamp expiryDate;
	private ResidentIdType residentIdType;
	private String agentNationality;
	private Timestamp issueDate;
	private Date agentDOB;
	private String issueCountry;
	private String storeId;
	private String organizationId;
	private Boolean isAgentRfiRequired;
	private String rfiAdditionalNames;
	private String rfiAddressCountry;
	private String rfiAddressStreetNumber;
	private String rfiAddressZoneNumber;
	private String rfiBuildingNumber;
	private String rfiCountryOfStudy;
	private String rfiPlaceOfBirth;
	private String rfiProfession;
	private String rfiSourcceOfFunds;
	private String rfiUnitNumber;
	private String rfiOtherNames;
	private AmlDisplayStatus amlDisplayStatus;
	private AmlResponseStatus amlResponseStatus;
	private String agentAltMobile;
	@JsonIgnore
	Timestamp createdOn;
	@JsonIgnore
	Timestamp updateTimestamp;
}
