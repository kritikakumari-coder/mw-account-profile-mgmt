package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateBankDto extends OrgUpdateDto {

	private OrganisationBeneficiaryBank updateBank;
	private List<String> imageIds;

	@JsonIgnore
	private OrganisationBeneficiaryBank orgBank;

}
