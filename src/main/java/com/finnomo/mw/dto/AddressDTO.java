package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.model.Address.AddressTypeEnum;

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
	private Long id;

	@JsonProperty(value = "addressType")
	private AddressTypeEnum addressType;

	@JsonProperty(value = "pinCode")
	private String pinCode;

	@JsonProperty(value = "city")
	private String city;

	@JsonProperty(value = "houseNo")
	private String houseNo;

	@JsonProperty(value = "zoneNumber")
	private String zoneNumber;

	@JsonProperty(value = "streetNumber")
	private String streetNumber;

	@JsonProperty(value = "unitNumber")
	private String unitNumber;

	@JsonProperty(value = "country")
	private String country;

	@JsonProperty(value = "addressLine1")
	private String addressLine1;

	@JsonProperty(value = "addressLine2")
	private String addressLine2;

	@JsonProperty(value = "addressLine3")
	private String addressLine3;

	@JsonProperty(value = "referenceId")
	private Long referenceId;

	@JsonProperty(value = "nationality")
	private String nationality;

	@JsonProperty(value = "state")
	private String state;

	@JsonProperty(value = "stateId")
	private String stateId;

	@JsonProperty(value = "cityId")
	private String cityId;
	
	@JsonProperty(value = "userType")
	private AddressUserType userType;

}
