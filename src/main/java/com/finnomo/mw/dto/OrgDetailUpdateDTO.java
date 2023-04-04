package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.OrganizationDetails;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
public class OrgDetailUpdateDTO extends AgentActionDto {

	private OrgUpdateRequestDto updateDetails;
	private Address addressOfEst;
	private Address addressOfHq;

//	Org Details Model
	@JsonIgnore
	private OrganizationDetails orgDetails;

}
