package com.finnomo.mw.dto;

import com.finnomo.mw.model.Address.AddressTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAddressDTO {

	@Schema(description = "This is pin code field", required = false)
	private String customerPinCode;

	@Schema(description = "This is city field", required = false)
	private String customerCity;

	@Schema(description = "This is customerBuildingName field", required = false)
	private String customerBuildingName;

	@Schema(description = "This is zoneNumber field", required = false)
	private String zoneNumber;

	@Schema(description = "This is street field", required = false)
	private String customerStreet;

	@Schema(description = "This is unitNumber field", required = false)
	private String unitNumber;

	@Schema(description = "This is country field", required = false)
	private String country;

	@Schema(description = "This is address type field", required = true)
	private AddressTypeEnum customerAddressType;
	
	@Schema(description = "This is Building number field")
	private String buildingNumber;
	
	@Schema(description = "This is town field")
	private String customerTown;
	
	@Schema(description = "This is longitude field")
	private String longitude;
	
	@Schema(description = "This is latitude field")
	private String latitude;

}
