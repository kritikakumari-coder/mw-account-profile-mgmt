package com.finnomo.mw.search.service;

import com.finnomo.mw.service.IR2PTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.SearchUserEnum;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserFactory {

	@Autowired
	private SearchUserProfile searchUserProfile;
	@Autowired
	private SearchUserAddress searchUserAddress;
	@Autowired
	private SearchUserKyc searchUserKyc;
	@Autowired
	private SearchUserRFI searchUserRFI;
	@Autowired
	private SearchUserLock searchUserLock;
	@Autowired
	private SearchUserOrganizationDetails searchUserOrganizationDetails;
	@Autowired
	private SearchUserSubKyc searchUserSubKyc;
	@Autowired
	private SearchUserSignatory searchUserSignatory;
	@Autowired
	private SearchUserCustomerAdditionalFields searchUserCustomerAdditionalFields;
	@Autowired
	private SearchUserOrgAdditionalFields searchUserOrgAdditionalFields;
	@Autowired
	private SearchUserVendorProfile searchUserVendorProfile;
	@Autowired
	private SearchUserOrgBank searchUserOrgBank;
	@Autowired
	private SearchUserOrgAgentCode searchUserOrgAgentCode;
	@Autowired
	private SearchUserAgentDetails searchUserAgentDetails;
	@Autowired
	private SearchUserOrgFunctionality searchUserOrgFunctionality;
	@Autowired
	private SearchUserCommission searchUserCommission;
	@Autowired
	private SearchWpsDetails searchWpsDetails;
	@Autowired
	private SearchCardDetails searchCardDetails;

	@Autowired
	private IR2PTransferService r2PTransferService;

	public SearchUserService getInstance(SearchUserEnum searchUserEnum) {
		SearchUserService userService = null;
		log.info("getInstance(), searchUserEnum: {}", searchUserEnum);
		switch (searchUserEnum) {
		case PROFILE:
			userService = searchUserProfile;
			break;
		case ADDRESS:
			userService = searchUserAddress;
			break;
		case KYC:
			userService = searchUserKyc;
			break;
		case RFI:
			userService = searchUserRFI;
			break;
		case LOCK:
			userService = searchUserLock;
			break;
		case ORGANIZATION_DETAIL:
			userService = searchUserOrganizationDetails;
			break;
		case SUB_KYC:
			userService = searchUserSubKyc;
			break;
		case SIGNATORY:
			userService = searchUserSignatory;
			break;
		case CUSTOMER_ADDITIONAL_FIELDS:
			userService = searchUserCustomerAdditionalFields;
			break;
		case ORG_ADDITIONAL_FIELDS:
			userService = searchUserOrgAdditionalFields;
			break;
		case VENDOR:
			userService = searchUserVendorProfile;
			break;
		case ORG_BANK:
			userService = searchUserOrgBank;
			break;
		case AGENT_CODE:
			userService = searchUserOrgAgentCode;
			break;
		case AGENT_DETAIL:
			userService = searchUserAgentDetails;
			break;
		case FUNCTIONALITY:
			userService = searchUserOrgFunctionality;
			break;
		case ORG_COMMISSION:
			userService = searchUserCommission;
			break;
		case WPS_DETAILS:
			userService = searchWpsDetails;
			break;
		case CARD_DETAILS:
			userService = searchCardDetails;
			break;
		case REQUEST_MONEY:
				userService = r2PTransferService;
				break;
		default:
			break;
		}
		return userService;
	}

}
