package com.finnomo.mw.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MerchantFunctionalityDTO {

	@ApiModelProperty(value = "cashIn enabled true/false")
	private Boolean cashIn;

	@ApiModelProperty(value = "cashOut enabled true/false")
	private Boolean cashOut;

	@ApiModelProperty(value = "organizationRegistration enabled true/false")
	private Boolean organizationRegistration;

	@ApiModelProperty(value = "customerRegistration enabled true/false")
	private Boolean customerRegistration;

	@ApiModelProperty(value = "digitalCapabilities enabled true/false")
	private Boolean digitalCapabilities;

}
