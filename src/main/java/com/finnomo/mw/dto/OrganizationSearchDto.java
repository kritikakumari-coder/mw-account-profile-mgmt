package com.finnomo.mw.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 
 * @author biswa.sahoo
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Builder
public class OrganizationSearchDto extends SearchDto {

	private static final long serialVersionUID = 8987800732295473264L;
	// fetch Organisation Details
	private String organisationCode;

	// common for both
	private String creatorMerchantCode;

	// search Organisation Details
	private String email;

	private String mobile;

	private String crNo;

	private List<SearchOrganisationDataDTO> searchOrganisationDataDTOs;

	private String name;

}
