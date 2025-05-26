package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrgBOAccessFunctionalityDTO {

	private Boolean cashIn;
	private Boolean cashOut;
	private Boolean organizationRegistration;
	private Boolean customerRegistration;
	private Boolean digitalCapabilities;
	private String ticketStatus;
	private Boolean utilityPayment;
	private Boolean cashInPOS;
	private Boolean customerPaymentPOS;
	private Boolean fundTransferBoCapabilities;
	private Boolean fundTransferApiCapabilities;
	private Boolean internationalRemittance;

}
