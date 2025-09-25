package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerVendorProfile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class CustomerSearchMasterDataObject extends SearchMasterDataObject {

	private CustomerProfile customerProfile;

	private CustomerKyc customerKyc;

	private List<CustomerAddressDTO> customerAddresses;

	private EventLockDataObject customerLockGrid;

	private CustomerVendorProfile customerVendorProfile;

	private AdditionalFieldsDTO additionalFields;
	
	private OrgWpsDetails wpsDetails;
	
	private List<FetchAvailableCardsDTO> cardDetails;

	private R2PRequestLinkInfo r2PRequestLinkInfo;

}
