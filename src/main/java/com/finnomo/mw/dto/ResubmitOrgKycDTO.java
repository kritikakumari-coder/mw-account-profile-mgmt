package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.SubKyc;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResubmitOrgKycDTO extends AgentActionDto {

	private String newCRN;
	private Long crnExpiryDate;
	private Long crnImageId;

	@JsonIgnore
	private OrganizationDetails organizationDetails;
	@JsonIgnore
	private CustomerKyc customerKyc;
	@JsonIgnore
	private List<SubKyc> subKycs;

}
