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

	private OrgWpsStatus wpsStatus;
	private String responseDescription;
	private String wpsRefefernceId;
	private String virtualIban;
	private String virtualActNumber;

}
