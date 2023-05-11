package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OrganizationAdditionalFieldsDTO {

	private String cr_expiry;
	private Boolean orgRfiRequired;
	private Boolean signatoryRfiRequired;
}
