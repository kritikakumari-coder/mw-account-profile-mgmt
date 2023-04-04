package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.DocumentType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.OrganizationDetails;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UpdateOrgKycExpiryDTO extends AgentActionDto {

	private String documentNumber;
	private DocumentType documentType;
	private Long documentExpiryDate;
	private Long documentImageId;

	@JsonIgnore
	private OrganizationDetails orgDetails;
	@JsonIgnore
	private CustomerKyc customerKyc;

}
