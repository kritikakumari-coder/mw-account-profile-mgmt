package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.SubKyc;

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
@JsonInclude(Include.NON_NULL)
public class OrganizationSearchMasterDataObject extends SearchMasterDataObject {

	private OrganizationDetails organisationDetails;

	private List<SubKyc> orgSubKYCList;

	private List<Agent> signatories;

	private Agent powerOfAttorney;

}
