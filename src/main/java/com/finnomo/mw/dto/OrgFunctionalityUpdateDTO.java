package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.RolesAccessMapping;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgFunctionalityUpdateDTO extends AgentActionDto {

	private MerchantFunctionalityDTO functionality;

//	internal Use
	@JsonIgnore
	private OrganizationDetails orgDetails;
	@JsonIgnore
	private RolesAccessMapping rolesAccessMapping;

}
