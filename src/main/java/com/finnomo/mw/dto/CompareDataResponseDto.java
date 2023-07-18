package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
public class CompareDataResponseDto {

	private List<OldNewValueDto> orgData;
	private List<OldNewValueDto> addressOfEst;
	private List<OldNewValueDto> addressOfHq;
	private OldNewValueDto imagesData;
	private List<OldNewValueDto> bankDetails;
	private List<OldNewValueDto> functionality;
	private List<OrganisationServiceChargeDTO> oldCommisionDetails;
	private List<OrganisationServiceChargeDTO> newCommisionDetails;

}
