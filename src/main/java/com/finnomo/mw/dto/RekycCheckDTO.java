package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RekycCheckDTO {
	
	private String mobile;
	private String customerId;
	private Boolean isApplicableForReKyc;
	private String rekycThreshold;
}
