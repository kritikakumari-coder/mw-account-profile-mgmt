package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.UserSubType;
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
	
	private Long storeId;

	private String email;

	private String mobile;

	private String agentName;

	private String agentCode;
	
	private String agentLevel;
	
	private String techUserId;

	private UserType userType;
	
	private UserSubType userSubType;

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
	@CreationTimestamp
	@Column(name = "created_on", nullable = false, updatable = false)
	Timestamp createdOn;

	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, updatable = true)
	Timestamp updateTimestamp;
}
