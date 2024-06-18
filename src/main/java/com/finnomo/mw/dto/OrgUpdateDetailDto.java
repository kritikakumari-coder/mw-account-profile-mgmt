package com.finnomo.mw.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrgUpdateDetailDto extends OrgUpdateDto {

	@Schema(description = "This is org update details field")
	private OrgUpdateRequestDto updateDetails;
	
	@Schema(description = "This is address of est field")
	private CustomerAddressDTO addressOfEst;
	
	@Schema(description = "This is address of hq field")
	private CustomerAddressDTO addressOfHq;
	
	@Schema(description = "This is signatories field")
	private List<SignatoryUpdateModel> signatories;
	
	@Schema(description = "This is power of attorney field")
	private SignatoryUpdateModel powerOfAttorney;
	
	@Schema(description = "This is image ids field")
	private List<String> imageIds;
	
	@Schema(description = "This is Organisation Service Charge field")
	private List<OrganisationServiceChargeDTO> organisationServiceCharge;
	
	@Schema(description = "This is shareholders field")
	private List<SignatoryUpdateModel> shareholders;
	
}
