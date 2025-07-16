package com.finnomo.mw.dto;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MerchantFunctionalityDTO {

	@ApiModelProperty(value = "cashIn enabled true/false")
	@Schema(description = "This is cash in field")
	private Boolean cashIn;

	@ApiModelProperty(value = "cashOut enabled true/false")
	@Schema(description = "This is cash out field")
	private Boolean cashOut;

	@ApiModelProperty(value = "organizationRegistration enabled true/false")
	@Schema(description = "This is organization registration field")
	private Boolean organizationRegistration;

	@ApiModelProperty(value = "customerRegistration enabled true/false")
	@Schema(description = "This is customer Registration field")
	private Boolean customerRegistration;
	
	@ApiModelProperty(value = "digitalCapabilities enabled true/false")
	@Schema(description = "This is digitalCapabilities  field")
	private Boolean digitalCapabilities;
	
	@ApiModelProperty(value = "utilityPayment enabled true/false")
	@Schema(description = "This is utilityPayment Merchant field")
	private Boolean utilityPayment;

	@ApiModelProperty(value = "cashInPOS enabled true/false")
	@Schema(description = "This is cash in POS field")
	private Boolean cashInPOS;

	@ApiModelProperty(value = "customerPaymentPOS enabled true/false")
	@Schema(description = "This is customer payment POS field")
	private Boolean customerPaymentPOS;

	@ApiModelProperty(value = "fundTransferBoCapabilities enabled true/false")
	@Schema(description = "This is fundTransferBoCapabilities  field")
	private Boolean fundTransferBoCapabilities;

	@ApiModelProperty(value = "fundTransferApiCapabilities enabled true/false")
	@Schema(description = "This is fundTransferApiCapabilities  field")
	private Boolean fundTransferApiCapabilities;

	@ApiModelProperty(value = "internationalRemittance enabled true/false")
	@Schema(description = "This is internationalRemittance  field")
	private Boolean internationalRemittance;

}
