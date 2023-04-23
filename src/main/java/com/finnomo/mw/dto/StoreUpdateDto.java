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
	private AddressDTO address;

	@NotNull
	private String storeId;

}
