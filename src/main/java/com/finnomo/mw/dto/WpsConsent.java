package com.finnomo.mw.dto;

import java.sql.Date;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.enums.WpsConsentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class WpsConsent {
	private Long id;
	private Long customerId;
	
	private String mobile;
	
	private String removedBy;
	private WpsConsentStatus status;
	private String referanceId;
	private Date lastUpdatedDateTime;
	private Long employerOrgId;
}
