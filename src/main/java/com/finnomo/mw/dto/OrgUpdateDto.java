package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateDto {

	private Long customerId;

	@JsonIgnore
	private BORequestType requestType;
	
	@JsonIgnore
	private Boolean isAutoApproved;

	@JsonIgnore
	private CustomerProfile customerProfile;
	
	@JsonIgnore
	private OrganizationDetails orgDetails;

}
