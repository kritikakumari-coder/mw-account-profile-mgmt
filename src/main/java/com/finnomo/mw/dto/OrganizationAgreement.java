package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class OrganizationAgreement {
	
	private String serviceOffering;
	
	private String averageExpectedTransactions;
	
}
