package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OrganizationAdditionalFieldsDTO {

	private String crExpiry;
	private Boolean orgRfiRequired;
	private Boolean signatoryRfiRequired;
	private String orgName;
	private Boolean isNotificationEnabled;
	private String crNo;
	private String adminAgentName;
	private String orgRfiMessage;
	private Boolean isBiometricPopUp;
	private Boolean WPSCapability;
	
	private String orgMobile;
}
