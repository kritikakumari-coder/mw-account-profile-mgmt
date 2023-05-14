package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.BORequestType;

/**
 * @author sagar.kalra
 */

@Service
public class BORequestServiceFactory {

	@Autowired
	private UpdateOrgDetailRequestService updateOrgDetailRequestService;

	@Autowired
	private UpdateOrgBankRequestService updateOrgBankRequestService;

	@Autowired
	private UpdateMerchantFunctionalityRequestService updateMerchantFunctionalityRequestService;

	public BORequest getInstance(BORequestType requestType) {
		BORequest boRequest = null;
		switch (requestType) {
		case UPDATE_ORG_DETAIL:
			boRequest = updateOrgDetailRequestService;
			break;
		case UPDATE_ORG_BANK_ACCOUNT:
			boRequest = updateOrgBankRequestService;
			break;
		case MERCHANT_FUNCTIONALITY:
			boRequest = updateMerchantFunctionalityRequestService;
			break;

		default:
			break;
		}

		return boRequest;
	}

}
