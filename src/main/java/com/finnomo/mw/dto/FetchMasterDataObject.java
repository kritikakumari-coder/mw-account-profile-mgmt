package com.finnomo.mw.dto;

import com.finnomo.mw.enums.UserType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class FetchMasterDataObject {
	

	public static FetchMasterDataObject getResponseMasterDataObject(UserType userType) {
		FetchMasterDataObject masterDataObject = null;
		switch (userType) {
		case CUSTOMER:
			masterDataObject = new CustomerFetchMasterDataObject();
			break;
		case ORGANIZATION:
			masterDataObject = new OrganizationFetchMasterDataObject();
			break;
		default:
			break;
		}
		return masterDataObject;
	}

	public static CustomerFetchMasterDataObject getCustomerMasterDataObject(
			FetchMasterDataObject fetchMasterDataObject) {
		return (CustomerFetchMasterDataObject) fetchMasterDataObject;
	}

	public static OrganizationFetchMasterDataObject getOrganizationMasterDataObject(
			FetchMasterDataObject fetchMasterDataObject) {
		return (OrganizationFetchMasterDataObject) fetchMasterDataObject;
	}

}
