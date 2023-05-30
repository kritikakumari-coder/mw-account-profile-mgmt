package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.UserSubType;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */
@Getter
@Setter
@NoArgsConstructor
public class StoreUpdateDto {

	private String mobile;
	private String email;
	private String residentId;
	private String firstName;
	private String lastName;
	private String middleName;
	private String organizationCode;
	private String nationality;
	private String storeLevel;
	private UserSubType userSubType;
	private String longitude;
	private String latitude;
	private CustomerAddressDTO address;
	private String commercialRegistrationNumber;
	private String merchantIdentifierParameter;
	private Boolean isStoreBalaceAlertEnabled;
	private Double cutoffBalance;
	private String location;

	@NotNull
	private Long storeId;

}
