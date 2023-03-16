package com.finnomo.mw.fetch.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.SearchUserEnum;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class FetchUserFactory {
	@Autowired
	private FetchUpdatedOrgDtls fetchUpdatedOrgDtls;
	
	public FetchUserService getInstance(SearchUserEnum searchUserEnum) {
		FetchUserService userService = null;
		log.info("getInstance(), searchUserEnum: {}", searchUserEnum);
		switch (searchUserEnum) {
		case UPDATED_ORG_DTLS:
			userService = fetchUpdatedOrgDtls;
			break;
		default:
			break;
		}
		return userService;
	}
	
}
