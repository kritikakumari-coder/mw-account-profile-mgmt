package com.finnomo.mw.dto;

import java.sql.Date;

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

	private Date dateOfBirth;

	private Integer ridExpiryStatus;

	private Integer visaExpiryStatus;

	private String expiryStatusMessage;
	
	private Date idExpiry;
	
	private Boolean kycRejectionFlag;
	
	private String kycRejectionMessage;
	
	private Boolean canKYCbeResubmittedViaApp ;
	
	private Boolean isBiometricPopUp;
	
	private String reKycMessage;

	private String kycPendingMessage;

	private String dormancyMessage;

	private Boolean isEcrCustomer;
}
