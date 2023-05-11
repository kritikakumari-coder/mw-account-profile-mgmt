package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.model.CustomerVendorProfile;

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
public class SearchMasterDataObject {

	private CustomerKyc customerKyc;

	private List<CustomerAddressDTO> customerAddresses;

	private EventLockDataObject customerLockGrid;

	private List<CustomerRFIFields> rfiFields;

	private AdditionalFieldsDTO additionalFields;

	private CustomerVendorProfile customerVendorProfile;
	
	private OrganizationAdditionalFieldsDTO organizationAdditionalFields; 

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
