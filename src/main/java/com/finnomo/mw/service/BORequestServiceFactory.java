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
		case ORGANIZATION_UPDATE:
			boRequest = updateOrgDetailRequestService;
			break;
		case ORGANIZATION_BANK_ACCOUNT_UPDATE:
			boRequest = updateOrgBankRequestService;
			break;
		case MERCHANT_FUNCTIONALITY_MODIFICATION:
			boRequest = updateMerchantFunctionalityRequestService;
			break;

		default:
			break;
		}

		return boRequest;
	}

}
