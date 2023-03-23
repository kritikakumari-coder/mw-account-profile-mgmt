package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class OrganizationFetchMasterDataObject extends FetchMasterDataObject {
	
	private UpdatedOrgDetailsResponseDTO updatedOrgDetails;
	
	private OrgAccessFunctionalities orgAccessFunctionalities;
	private OrgAccessRoles orgAccessRoles;

}
