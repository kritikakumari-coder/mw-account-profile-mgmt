/**
 * 
 */
package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */

@Component
public class RolesAccessMappingRepository {

	@Autowired
	private WebClientUtility webClient;

	public List<String> findAllByMerchantSubTypeAndOrgSubType(String agentType, String userSubType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.MERCHANT_SUB_TYPE, agentType, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.ORG_SUB_TYPE, userSubType, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.IS_ACTIVE, true, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.ROLE_ACCESS_MAPPING, criterias, null);

		return webClient.getInstances(responseDto, String.class);
	}
}
