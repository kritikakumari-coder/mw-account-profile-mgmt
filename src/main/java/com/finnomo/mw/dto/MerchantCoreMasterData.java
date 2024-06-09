package com.finnomo.mw.dto;

import java.util.ArrayList;
import java.util.List;

import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrgCommission;
import com.finnomo.mw.model.OrganisationBeneficiaryBank;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.SubKyc;
import com.finnomo.mw.model.UserDetail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantCoreMasterData {

	private CustomerKyc customerKyc;

	private List<SubKyc> orgSubKycList;

	private List<Address> orgAddress;
	private OrganizationDetails organizationDetails;
	private CustomerProfile customerProfile;
	private OrganisationBeneficiaryBank orgBeneficiaryBank;
	private UserDetail userDetail;
	private List<SignatoryModel> signatories;
	private SignatoryModel powerOfAttorney;
	private List<OrgCommission> orgServiceCharge;
	private AgentDetail agentDetail;


	public void addOrgAddress(Address address) {
		if (this.orgAddress == null)
			orgAddress = new ArrayList<>();
		this.orgAddress.add(address);
	}
	public void addSignatory(SignatoryModel signatoryModel) {
		if (this.signatories == null)
			signatories = new ArrayList<>();
		this.signatories.add(signatoryModel);
	}


}
