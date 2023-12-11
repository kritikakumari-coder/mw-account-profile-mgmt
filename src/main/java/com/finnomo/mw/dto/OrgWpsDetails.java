package com.finnomo.mw.dto;

import com.finnomo.mw.enums.OrgWpsStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrgWpsDetails {

	Boolean wpsUser;
	private OrgWpsStatus wpsStatus;
	private String responseDescription;
	private String virtualIban;
	private String virtualAccountNumber;
	private String employerName;
	private String termsAndConditionsPgUrl;
	private Long wpsConsentDate;
	private Long employerId;
	private String wpsConsentStatus;
	private Long wpsReferenceId;
}
