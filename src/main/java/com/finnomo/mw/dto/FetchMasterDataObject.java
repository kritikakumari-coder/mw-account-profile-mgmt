package com.finnomo.mw.dto;

import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FetchMasterDataObject {
	

	private BalanceResponseDTO userBalanceDTO;
	private AmlRfiResponseDTO userAmlRfiData;
	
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
