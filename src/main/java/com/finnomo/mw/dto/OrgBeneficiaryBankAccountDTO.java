package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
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
public class OrgBeneficiaryBankAccountDTO extends AgentInfoDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3062345818950467557L;

	@NotBlank
	@NotEmpty
	@NotNull
	private String organizationCode;

	private String iBan;

	@NotNull
	@NotBlank
	@NotEmpty
	private String beneficiaryName;

	private String addressLine1;

	private String addressLine2;

	private String addressLine3;

	@NotNull
	@NotBlank
	private String accountNumber;

	@NotNull
	@NotBlank
	private String swiftCode;

	@NotNull
	@NotBlank
	private String bankName;

	private String branchName;

	@NotNull
	@NotBlank
	private String branchAddress;

	private OrganizationSubAccountType organisationSubAccountType;

	private UserType orgUserType;

	private UserSubType orgUserSubType;
}
