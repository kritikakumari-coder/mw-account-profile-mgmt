package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SubKYCTypes;
import com.finnomo.mw.model.SubKyc;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class SubKycRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String CUSTOMER_KYC_ID = "customerKycId";
	private static final String IS_ACTIVE = "isActive";
	private static final String SUB_KYC_TYPE = "subKycType";

	public List<SubKyc> findAllByCustomerKycId(Long customerKycId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(CUSTOMER_KYC_ID, customerKycId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SUB_KYC, criterias, null);

		return webClient.getInstances(responseDto, SubKyc.class);

	}

	public List<SubKyc> findAllByCustomerKycIdAndIsActive(Long customerKycId, Boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_KYC_ID, customerKycId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SUB_KYC, criterias, null);

		return webClient.getInstances(responseDto, SubKyc.class);
	}

	public List<SubKyc> findAllByCustomerKycIdAndIsActiveAndSubKycTypesIn(Long customerKycId, Boolean isActive,
			List<SubKYCTypes> subKYCTypes) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_KYC_ID, customerKycId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.EQUAL),
				new SearchCriteria(SUB_KYC_TYPE, subKYCTypes, SearchOperation.IN));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SUB_KYC, criterias, null);

		return webClient.getInstances(responseDto, SubKyc.class);
	}

	public List<SubKyc> findAllByCustomerIdAndIsActive(Long customerId, Boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, String.valueOf(customerId), SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SUB_KYC, criterias, null);

		return webClient.getInstances(responseDto, SubKyc.class);
	}
}
