package com.finnomo.mw.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class KYCRejectionDTO {
	private boolean canKYCbeResubmittedViaApp;
	private String message;
}
