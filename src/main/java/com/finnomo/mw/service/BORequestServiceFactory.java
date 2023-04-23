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

	@Autowired
	private UpdateOrgKycExpiryRequestService updateOrgKycExpiryRequestService;

	@Autowired
	private ResubmitOrgKycRequestService resubmitOrgKycRequestService;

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
		case UPDATE_ORG_KYC:
			boRequest = updateOrgKycExpiryRequestService;
			break;
		case RESUBMIT_ORG_KYC:
			boRequest = resubmitOrgKycRequestService;
			break;

		default:
			break;
		}

		return boRequest;
	}

}
