package com.finnomo.mw.dto;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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
	
	@ApiModelProperty(value = "wpsCapability enabled true/false")
	@Schema(description = "This is wpsCapability  field")
	private Boolean wpsCapability;
	
	@ApiModelProperty(value = "storeTerminalManagement enabled true/false")
	@Schema(description = "This is storeTerminalManagement  field")
	private Boolean storeTerminalManagement;
	
	private Long agentId;
	
	private CustomerAddressDTO cardDeliveryAddress;

}
