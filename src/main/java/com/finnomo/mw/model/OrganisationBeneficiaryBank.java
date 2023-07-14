package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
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

	public enum OrganizationSubAccountType {
		PREPAID, POSTPAID, GENERAL, UTILITY_KARAWA
	}

	@Schema(description = "This is org beneficiary id field")
	private Long organizationBeneficiaryId;
	@Schema(description = "This is organization code field")
	private Long organizationCode;
	@JsonProperty("iBan")
	@Schema(description = "This is iBan field")
	private String iBan;
	@Schema(description = "This is beneficiary name field")
	private String beneficiaryName;
	@Schema(description = "This is address line 1 field")
	private String addressLine1;
	@Schema(description = "This is address line 2 field")
	private String addressLine2;
	@Schema(description = "This is address line 3 field")
	private String addressLine3;
	@Schema(description = "This is account number field")
	private String accountNumber;
	@Schema(description = "This is swift code field")
	private String swiftCode;
	@Schema(description = "This is bank name field")
	private String bankName;
	@Schema(description = "This is branch name field")
	private String branchName;
	@Schema(description = "This is branch address field")
	private String branchAddress;
	@Schema(description = "This is active field")
	private Boolean isActive;
	private Timestamp updatedTimestamp;
	private Timestamp creationTimestamp;
	private Timestamp deletionTimestamp;
	@Schema(description = "This is account verified field")
	private Boolean isAccountVerified;
	@Schema(description = "This is organization sub account type field")
	private OrganizationSubAccountType organizationSubAccountType;

}
