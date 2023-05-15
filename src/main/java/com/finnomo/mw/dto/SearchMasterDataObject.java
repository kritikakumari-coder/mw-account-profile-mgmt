package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class SearchMasterDataObject {

	private SearchRFIResponseDto rfiResponseDto;

	public static SearchMasterDataObject getResponseMasterDataObject(UserType userType) {
		SearchMasterDataObject masterDataObject = null;
		switch (userType) {
		case CUSTOMER:
			masterDataObject = new CustomerSearchMasterDataObject();
			break;
		case ORGANIZATION:
			masterDataObject = new OrganizationSearchMasterDataObject();
			break;
		default:
			break;
		}
		return masterDataObject;
	}

	public static String getResponseKey(UserType userType) {
		switch (userType) {
		case CUSTOMER:
			return "customerList";
		case ORGANIZATION:
			return "organizationList";
		default:
			break;
		}
		return null;
	}

	public static CustomerSearchMasterDataObject getCustomerMasterDataObject(
			SearchMasterDataObject searchMasterDataObject) {
		return (CustomerSearchMasterDataObject) searchMasterDataObject;
	}

	public static OrganizationSearchMasterDataObject getOrganizationMasterDataObject(
			SearchMasterDataObject searchMasterDataObject) {
		return (OrganizationSearchMasterDataObject) searchMasterDataObject;
	}

}
