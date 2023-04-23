package com.finnomo.mw.dto;

import com.finnomo.mw.model.OrganisationBeneficiaryBank.OrganizationSubAccountType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrganizationBankDetails {

	// Same fields name as its Model class OrganisationBeneficiaryBank
	private String iBan;

	private String beneficiaryName;

	private String addressLine1;

	private String addressLine2;

	private String addressLine3;

	private String accountNumber;

	private String swiftCode;

	private String bankName;

	private String branchName;

	private String branchAddress;

	private OrganizationSubAccountType organizationSubAccountType;
}
