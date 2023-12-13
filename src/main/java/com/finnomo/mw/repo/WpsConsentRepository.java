package com.finnomo.mw.repo;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.WpsConsent;
import com.finnomo.mw.enums.WpsConsentStatus;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class WpsConsentRepository {
	@Autowired
	private WebClientUtility webClient;
	
	public static final String CUSTOMER_ID = "customerId";
	public static final String MOBILE = "mobile";
	public static final String CONSENT_STATUS = "status";
	public static final String LAST_UPDATE_TIME = "lastUpdatedDateTime";
	
	public WpsConsent findFirstByCustomerId(Long customerId) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.WPS_CONSENT, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, WpsConsent.class);
	}
	
	public WpsConsent findFirstByMobile(String mobile) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.WPS_CONSENT, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, WpsConsent.class);
	}
	
	public WpsConsent findFirstByCustomerIdAndMobile(Long customerId,String mobile) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL),
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.WPS_CONSENT, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, WpsConsent.class);
	}
	
	public WpsConsent save(WpsConsent wpsConsent) {
		return webClient.saveCore(CoreAPIConstants.WPS_CONSENT, wpsConsent, WpsConsent.class);
	}

    public List<WpsConsent> findAllByStatusAndLastUpdatedDateTimeGreaterThanEqual(
            WpsConsentStatus consentStatus, Timestamp timestamp) {
        List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CONSENT_STATUS, consentStatus, SearchOperation.EQUAL),
				new SearchCriteria(LAST_UPDATE_TIME, timestamp, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.WPS_CONSENT, criterias,
				null);

		return webClient.getInstances(responseDTO, WpsConsent.class);
    }

}
