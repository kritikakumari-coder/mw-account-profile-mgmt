package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrgUpdateBankDto extends OrgUpdateDto {

	@Schema(description = "This is update Bank details field")
	private OrganisationBeneficiaryBank updateBank;
	private List<String> imageIds;

	@JsonIgnore
	private OrganisationBeneficiaryBank orgBank;

}
