package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CountryNationalityA2A3Model;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author sagar.kalra
 */
@Service
public class CountryNationalityA2A3ModelRepository {

	private static final String COUNTRY_NATIONALITY = "countryNationality";
	private static final String COUNTRY_A2_CODE = "countryA2Code";
	private static final String COUNTRY_A3_CODE = "countryA3Code";
	private static final String COUNTRY_NAME = "countryName";
	

	@Autowired
	private WebClientUtility webClient;

	public CountryNationalityA2A3Model findByCountryNationalityIgnoreCase(String countryNationality) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(COUNTRY_NATIONALITY, countryNationality, SearchOperation.EQUAL_IGNORE_CASE),
						new SearchCriteria(true, COUNTRY_NAME, countryNationality, SearchOperation.EQUAL_IGNORE_CASE));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.COUNTRY_NATIONALITY,
				criterias, null);
		return webClient.getFirstInstance(responseDTO, CountryNationalityA2A3Model.class);
	}
	
	public CountryNationalityA2A3Model findByCountryCode(String countryCode) {
		List<SearchCriteria> criteria=null;
		if(countryCode.length()==2)
			criteria= Arrays.asList(new SearchCriteria(COUNTRY_A2_CODE, countryCode, SearchOperation.MATCH));
		else if(countryCode.length()==3)
			criteria= Arrays.asList(new SearchCriteria(COUNTRY_A3_CODE, countryCode, SearchOperation.MATCH));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.COUNTRY_NATIONALITY,
				criteria, null);
		return webClient.getFirstInstance(responseDTO, CountryNationalityA2A3Model.class);
	}

}
