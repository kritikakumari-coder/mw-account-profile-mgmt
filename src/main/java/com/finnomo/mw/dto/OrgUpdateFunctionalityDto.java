package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.RolesAccessMapping;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateFunctionalityDto extends OrgUpdateDto {

	private MerchantFunctionalityDTO functionality;

//	internal use
	@JsonIgnore
	private RolesAccessMapping rolesAccessMapping;

}
