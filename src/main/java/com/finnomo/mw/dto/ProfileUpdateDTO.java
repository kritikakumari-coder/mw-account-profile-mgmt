package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.AccountType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProfileUpdateDTO {

	@Schema(description = "This is customer id field")
	private Long customerId;
	@Schema(description = "This is app Language field")
	private String appLanguage;
	@Schema(description = "This is notification enabled field")
	private Boolean isNotificationEnabled;

	@Schema(description = "This is source of funds field", required = false)
	private String sourceOfFunds;

	@Schema(description = "This is txn Email Notification Enabled field", required = false)
	private Boolean isTxnEmailNotificationEnabled;

	@Schema(description = "This is Account Type field")
	private AccountType accountType;

	@Schema(description = "This is country of birth field", required = false)
	private String countryOfBirth;

	@Schema(description = "This is father's name field", required = false)
	private String fatherName;

	@Schema(description = "This is place of birth field", required = false)
	private String placeOfBirth;

	@Schema(description = "This is profession field", required = false)
	private String profession;

	@Schema(description = "This is Sponsor field")
	private String sponsor;

	@Schema(description = "This is expectedIncome field")
	private String expectedIncome;

	@Schema(description = "This is country of study field", required = false)
	private String countryOfStudy;

	@Schema(description = "This is countryOfResidence field")
	private String countryOfResidence;

	@Schema(description = "This is agent code field", required = false)
	private String agentCode;

	@Schema(description = "This is customer address field", required = false)
	private List<CustomerAddressDTO> customerAddress;

	@Schema(description = "This is additionalName field", required = false)
	private String additionalName;

	@Schema(description = "This is isRfiUpdate field", required = false)
	private Boolean isRfiUpdate;

	// consumed via diff api
	private String mobile;

    @Schema(description = "This is defaultWallet field", required = false)
    private Boolean defaultWallet;

    @Schema(description = "This is accountAlias field", required = false)
    private String accountAlias;

    @Schema(description = "This is agent email field", required = false)
    private String email;

    @Schema(description = "This is agent access role name field", required = false)
    private String accessRoleName;

}
