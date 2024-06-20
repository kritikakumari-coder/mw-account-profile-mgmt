package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerVendorProfile;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.SubKyc;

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
public class OrganizationSearchMasterDataObject extends SearchMasterDataObject {

	private CustomerProfile orgProfile;

	private CustomerKyc orgKyc;

	private EventLockDataObject orgLockGrid;

	private CustomerVendorProfile orgVendorProfile;

	private SearchOrganizationDetailDto orgDetails;

	private List<SubKyc> orgSubKYCList;

	private List<SearchAgentResponseDto> signatories;

	private SearchAgentResponseDto powerOfAttorney;

	private CustomerAddressDTO addressOfHQ;

	private CustomerAddressDTO addressOfEst;

	private OrganizationAdditionalFieldsDTO orgAdditionalFields;

	private List<OrganisationBeneficiaryBank> orgBankDetails;

	private AgentCodeConfig agentCodeDetails;

	private AgentDetail agentDetail;

	private OrgBOAccessFunctionalityDTO orgAccessFunctionalityDTO;
	
	private List<OrganisationServiceChargeDTO> organisationServiceCharge;

	private CustomerAddressDTO cardDeliveryAddress;

	private OrgWpsDetails wpsDetails;
	
	private List<SearchAgentResponseDto> shareholders;

}
