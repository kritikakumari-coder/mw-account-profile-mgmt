package com.finnomo.mw.dto;

import com.finnomo.mw.enums.AccountType;
import com.finnomo.mw.model.OrganizationDetails.SettlementOption;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrgUpdateRequestDto {

	@Schema(description = "This is org sector field")
	private String orgSector;
	@Schema(description = "This is notification email field")
	private String notificationEmail;
	@Schema(description = "This is digital capabilities field")
	private Boolean digitalCapabilities;
	@Schema(description = "This is merchant url field")
	private String merchantUrl;
	@Schema(description = "This is payment notifications field")
	private Boolean paymentNotifications;
	@Schema(description = "This is landline field")
	private String landline;
	@Schema(description = "This is service offerings field")
	private String serviceOffering;
	@Schema(description = "This is average expected transactions field")
	private String averageExpectedTransactions;
	@Schema(description = "This is business category field")
	private String businessCategory;
	@Schema(description = "This is vat reg no field")
	private String vatRegNo;
	@Schema(description = "This is vat status field")
	private String vatStatus;
	@Schema(description = "This is number of branches field")
	private String noOfBranches;
	@Schema(description = "This is settlement option field")
	private SettlementOption settlementOption;
	@Schema(description = "This is commission type field")
	private String commissionType;
	@Schema(description = "This is trade name field")
	private String tradeName;
	@Schema(description = "This is auto store clearance field")
	private String autoStoreClearance;
	@Schema(description = "This is cut off balance field")
	private Double cutoffBalance;

	@Schema(description = "This is org name field")
	private String orgName;
	@Schema(description = "This is agent code field")
	private String agentCode;
	@Schema(description = "This is longitude field")
	private String longitude;
	@Schema(description = "This is latitude field")
	private String latitude;
	@Schema(description = "This is app language field")
	private String appLanguage;
	@Schema(description = "This is is Txn Email notification enabled field")
	private Boolean isTxnEmailNotificationEnabled;
	@Schema(description = "This is is notification enabled field")
	private Boolean isNotificationEnabled;

	@Schema(description = "This is cr no field")
	private String crNo;
	@Schema(description = "This is cr expiry field, format: dd-MM-yyyy")
	private String crExpiry;
	@Schema(description = "This is cc Expiry field")
	private String ccExpiry;
	@Schema(description = "This is cc Establishment number field")
	private String ccEstablishmentNumber;
	@Schema(description = "This is account type field")
	private AccountType accountType;
	@Schema(description = "This is store clearance frequency field")
	private String storeClearanceFrequency;
	@Schema(description = "This is rfi required field")
	private Boolean isRfiRequired;

	@Schema(description = "This is est date field")
	private Long estDate;
	@Schema(description = "This is est remarks field")
	private String estRemarks;
	@Schema(description = "This is overseas branch field")
	private String overseasBranch;
	@Schema(description = "This is pa declaration field")
	private String paDeclaration;
	@Schema(description = "This is place of est field")
	private String placeOfEst;
	@Schema(description = "This is place of  Biometric PopUp")
	private Boolean isBiometricPopUp;
	
	@Schema(description = "This is adminAgent email field")
	private String adminAgentEmail;
	private Boolean fundTransferBoCapabilities;
	private Boolean fundTransferApiCapabilities;

}
