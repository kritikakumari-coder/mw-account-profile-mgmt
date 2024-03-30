/**
 * 
 */
package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.DefaultAccessRights;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */
@Component
public class DefaultAccessRightsRepository {
	

	
	@Autowired
	private WebClientUtility webClient;
	
	public List<DefaultAccessRights> findByUserType(String userType){
		List<SearchCriteria> params = new ArrayList<>();
		params.add(new SearchCriteria(ApplicationConstants.USER_TYPE, userType, SearchOperation.EQUAL_IGNORE_CASE));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.DEFAULT_ACCESS+CoreAPIConstants.SLASH, params, null);
		return webClient.getInstances(responseDTO, DefaultAccessRights.class);
	}

}
