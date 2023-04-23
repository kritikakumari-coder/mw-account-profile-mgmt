package com.finnomo.mw.model;

import lombok.Data;

@Data
public class CountryNationalityMapping {

	long countryId;

	private long countryCode;

	private String countryName;

	private String countryNationality;

	private String countryA2Code;

	private String countryA3Code;

	private String countryCurrency;

	private String currencyCode;
}
