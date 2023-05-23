package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.Address;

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

	private OrgUpdateRequestDto updateDetails;
	private Address addressOfEst;
	private Address addressOfHq;
	private List<SignatoryUpdateModel> signatories;
	private SignatoryUpdateModel powerOfAttorney;
	private List<String> imageIds;
}
