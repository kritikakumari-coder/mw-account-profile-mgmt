package com.finnomo.mw.model;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CountryNationalityA2A3Model {
	long countryId;

	private long countryCode;

	private String countryName;

	private String countryNationality;

	private String countryA2Code;

	private String countryA3Code;

	Timestamp updatedTimeStamp;

	private String countryCurrency;

	private String currencyCode;

}
