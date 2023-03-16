package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.model.OrgBank.OrganisationSubAccountType;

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
@AllArgsConstructor
@NoArgsConstructor
public class OrganisationBeneficiaryBank {

	private Long organisationBeneficiaryId;
	private Long organisationCode;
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
	private Boolean isActive;
	private OrganisationSubAccountType organisationSubAccountType;
	private Timestamp updatedTimestamp;
	private Timestamp creationTimestamp;
	private Timestamp deletionTimestamp;
	private Boolean isAccountVerified;

}
