package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganizationDetails;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@ToString
public class OrgBankUpdateDTO extends AgentActionDto {

	private OrganisationBeneficiaryBank updateBank;

//	Org Details Model
	@JsonIgnore
	private OrganizationDetails orgDetails;

	@JsonIgnore
	private OrganisationBeneficiaryBank orgBank;

}
