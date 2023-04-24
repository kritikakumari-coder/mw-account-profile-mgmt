package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;

/**
 * @author sagar.kalra
 */

public interface SearchUserService {

	void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData);

	default Object search(HttpServletRequest request, CustomerProfile customerProfile) {
		// do own implementation
		return null;
	};

}
