package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MerchantDetails {
	private String walletBalance;
	private Long registrationDateTime;
	private Long deRegistrationDateTime;
	private String merchantId;

}