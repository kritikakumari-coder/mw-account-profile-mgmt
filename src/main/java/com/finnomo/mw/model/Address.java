package com.finnomo.mw.model;

import com.finnomo.mw.enums.AddressUserType;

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
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class Address {

	public enum AddressTypeEnum {
		PRIMARY, SECONDARY, OTHER,DELIVERY
	}

	@Schema(description = "This is address id field")
	private Long id;
	@Schema(description = "This is address type field")
	private AddressTypeEnum addressType;
	@Schema(description = "This is pin code field")
	private String pinCode;
	@Schema(description = "This is city field")
	private String city;
	@Schema(description = "This is zone number field")
	private String zoneNumber;
	@Schema(description = "This is street number field")
	private String streetNumber;
	@Schema(description = "This is unit number field")
	private String unitNumber;
	@Schema(description = "This is country field")
	private String country;
	@Schema(description = "This is house number field")
	private String houseNo;
	@Schema(description = "This is address line 1 field")
	private String addressLine1;
	@Schema(description = "This is address line 2 field")
	private String addressLine2;
	@Schema(description = "This is address line 3 field")
	private String addressLine3;
	@Schema(description = "This is reference id field")
	private Long referenceId;
	@Schema(description = "This is nationality field")
	private String nationality;
	@Schema(description = "This is state field")
	private String state;
	@Schema(description = "This is state id field")
	private String stateId;
	@Schema(description = "This is city id field")
	private String cityId;
	@Schema(description = "This is customer id field")
	private Long customerId;
	@Schema(description = "This is deleted field field")
	private Boolean isDeleted;
	@Schema(description = "This is user type field")
	private AddressUserType userType;
	@Schema(description = "This is signatory id field")
	private Long signatoryId;
	@Schema(description = "This is town field")
	private String town;
	@Schema(description = "This is building number field")
	private String buildingNumber;

}
