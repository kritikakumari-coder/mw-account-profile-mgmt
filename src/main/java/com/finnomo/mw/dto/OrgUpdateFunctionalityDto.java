package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.RolesAccessMapping;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateFunctionalityDto extends OrgUpdateDto {

	@Schema(description = "This is merchant functionality field")
	private MerchantFunctionalityDTO functionality;

//	internal use
	@JsonIgnore
	private RolesAccessMapping rolesAccessMapping;

}
