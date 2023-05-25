package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.OauthAccessToken;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OauthAccessTokenRepository {

	@Autowired
	private WebClientUtility webClient;
	private static final String USERNAME = "username";
	private static final String USER_DETAIL_ID = "userDetailId";
	

	public OauthAccessToken findByUserId(Long userDetailId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_DETAIL_ID, userDetailId, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SESSION_MANAGEMENT, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, OauthAccessToken.class);
	}

	public OauthAccessToken findByUsername(String username) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USERNAME, username, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.SESSION_MANAGEMENT, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, OauthAccessToken.class);
	}
}