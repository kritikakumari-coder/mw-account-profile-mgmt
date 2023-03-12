package com.finnomo.mw.model;

import java.io.Serializable;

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
public class Address implements Serializable {

	private static final long serialVersionUID = 8738084996206557489L;

	public enum AddressTypeEnum {
		PRIMARY, SECONDARY, OTHER
	}

	private Long id;
	private AddressTypeEnum addressType;
	private String pinCode;
	private String city;
	private String zoneNumber;
	private String streetNumber;
	private String unitNumber;
	private String country;
	private String houseNo;
	private String addressLine1;
	private String addressLine2;
	private String addressLine3;
	private Long referenceId;
	private String nationality;
	private String state;
	private String stateId;
	private String cityId;
	private Long customerId;
	private Boolean isDeleted;
}
