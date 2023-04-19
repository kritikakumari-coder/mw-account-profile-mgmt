package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdditionalFieldsDTO {
	private String walletLimit;

	private Boolean isRfiRequired;

	private String rfiRequiredMessage;

	private Integer profileCompletionIndex;

	private Boolean isBiometricEnabled;
}
