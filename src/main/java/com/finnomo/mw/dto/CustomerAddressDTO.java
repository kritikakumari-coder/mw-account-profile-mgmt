package com.finnomo.mw.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
public class CustomerAddressDTO {

	@ApiModelProperty(value = "pin code", required = false)
	private String customerPinCode;

	@ApiModelProperty(value = "city", required = false)
	private String customerCity;

	@ApiModelProperty(value = "town", required = false)
	private String customerTown;

	@ApiModelProperty(value = "customerBuildingName", required = false)
	private String customerBuildingName;

	@ApiModelProperty(value = "zoneNumber", required = false)
	private String zoneNumber;

	@ApiModelProperty(value = "street", required = false)
	private String customerStreet;

	@ApiModelProperty(value = "unitNumber", required = false)
	private String unitNumber;

	@ApiModelProperty(value = "country", required = false)
	private String country;

	@ApiModelProperty(value = "address type", required = false)
	private String customerAddressType;

}
