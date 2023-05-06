package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateBankDto extends OrgUpdateDto {

	private OrganisationBeneficiaryBank updateBank;

	@JsonIgnore
	private OrganisationBeneficiaryBank orgBank;

}
