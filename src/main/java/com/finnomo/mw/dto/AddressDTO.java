package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.model.Address.AddressTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class AddressDTO {

	@JsonProperty(value = "id")
	@Schema(description = "This is address id field")
	private Long id;

	@JsonProperty(value = "addressType")
	@Schema(description = "This is address type field")
	private AddressTypeEnum addressType;

	@JsonProperty(value = "pinCode")
	@Schema(description = "This is pin code field")
	private String pinCode;

	@JsonProperty(value = "city")
	@Schema(description = "This is city field")
	private String city;

	@JsonProperty(value = "houseNo")
	@Schema(description = "This is house number field")
	private String houseNo;

	@JsonProperty(value = "zoneNumber")
	@Schema(description = "This is zone number field")
	private String zoneNumber;

	@JsonProperty(value = "streetNumber")
	@Schema(description = "This is street number field")
	private String streetNumber;

	@JsonProperty(value = "unitNumber")
	@Schema(description = "This is unit number field")
	private String unitNumber;

	@JsonProperty(value = "country")
	@Schema(description = "This is country field")
	private String country;

	@JsonProperty(value = "addressLine1")
	@Schema(description = "This is address Line 1 field")
	private String addressLine1;

	@JsonProperty(value = "addressLine2")
	@Schema(description = "This is address line 2 field")
	private String addressLine2;

	@JsonProperty(value = "addressLine3")
	@Schema(description = "This is address line 3 field")
	private String addressLine3;

	@JsonProperty(value = "referenceId")
	@Schema(description = "This is reference id field")
	private Long referenceId;

	@JsonProperty(value = "nationality")
	@Schema(description = "This is nationality field")
	private String nationality;

	@JsonProperty(value = "state")
	@Schema(description = "This is state field")
	private String state;

	@JsonProperty(value = "stateId")
	@Schema(description = "This is state id field")
	private String stateId;

	@JsonProperty(value = "cityId")
	@Schema(description = "This is city id field")
	private String cityId;
	
	@JsonProperty(value = "userType")
	private AddressUserType userType;

}
