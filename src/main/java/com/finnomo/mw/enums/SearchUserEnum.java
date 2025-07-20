package com.finnomo.mw.enums;

import lombok.ToString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * @author sagar.kalra
 */
@ToString
public enum SearchUserEnum {

	PROFILE, KYC, ADDRESS, RFI, LOCK, ORGANIZATION_DETAIL, SUB_KYC, SIGNATORY, UPDATED_ORG_DTLS, UPDATED_ORG_BANK_DTLS,
	AGENT_ACCESS_RIGHTS,ORG_COMMISSION, CARD_DETAILS,REQUEST_MONEY,

	BALANCE, AML_RFI, ACCESS_ROLES, ORG_ACCESS_FUNC, WALLET, ORG_AGENT, CUSTOMER_ADDITIONAL_FIELDS, ORG_STORE, VENDOR,
	ORG_ADDITIONAL_FIELDS, ORG_BANK, AGENT_CODE, AGENT_DETAIL, FUNCTIONALITY, TERMINAL, WPS_DETAILS;

	// Dont change order of this list. Always add in end
	private static List<SearchUserEnum> customerSearches = Arrays.asList(PROFILE, KYC, ADDRESS, RFI, LOCK, BALANCE,
			AML_RFI, WALLET, CUSTOMER_ADDITIONAL_FIELDS, VENDOR,WPS_DETAILS, CARD_DETAILS,REQUEST_MONEY);

	// Dont change order of this list. Always add in end
	private static List<SearchUserEnum> organizationSearches = Arrays.asList(PROFILE, ORGANIZATION_DETAIL, KYC, ADDRESS,
			RFI, LOCK, SUB_KYC, SIGNATORY, UPDATED_ORG_DTLS, UPDATED_ORG_BANK_DTLS, BALANCE, AML_RFI, ACCESS_ROLES,
			ORG_ACCESS_FUNC, WALLET, ORG_AGENT, ORG_STORE, ORG_BANK, AGENT_CODE, AGENT_DETAIL, ORG_ADDITIONAL_FIELDS,
			FUNCTIONALITY, AGENT_ACCESS_RIGHTS, TERMINAL,ORG_COMMISSION,WPS_DETAILS);

	public static List<SearchUserEnum> getSearches(UserType userType) {
		List<SearchUserEnum> searches = new ArrayList<>();
		switch (userType) {
		case CUSTOMER:
			searches = customerSearches;
			break;
		case ORGANIZATION:
			searches = organizationSearches;
			break;
		default:
			break;
		}
		return searches;
	}

	public static boolean isValidSearch(UserType userType, SearchUserEnum searchUserEnum) {
		boolean result = false;
		switch (userType) {
		case CUSTOMER:
			result = isValidCustomerSearch(searchUserEnum);
			break;
		case ORGANIZATION:
		case STORE:
			result = isValidOrganizationSearch(searchUserEnum);
			break;
		default:
			break;
		}
		return result;
	}

	public static boolean isValidCustomerSearch(String serachUser) {
		SearchUserEnum serach = from(serachUser);
		return isValidCustomerSearch(serach);
	}

	public static boolean isValidCustomerSearch(SearchUserEnum serachUser) {
		return customerSearches.contains(serachUser);
	}

	public static boolean isValidOrganizationSearch(String serachUser) {
		SearchUserEnum serach = from(serachUser);
		return isValidOrganizationSearch(serach);
	}

	public static boolean isValidOrganizationSearch(SearchUserEnum serachUser) {
		return organizationSearches.contains(serachUser);
	}

	public static SearchUserEnum from(String name) {
		for (SearchUserEnum search : SearchUserEnum.values()) {
			if (search.name().equalsIgnoreCase(name)) {
				return search;
			}
		}
		return null;
	}

}
