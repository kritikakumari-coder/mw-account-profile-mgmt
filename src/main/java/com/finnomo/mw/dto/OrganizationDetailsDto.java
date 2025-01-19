package com.finnomo.mw.dto;

import com.finnomo.mw.enums.OrganizationType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.model.OrganizationDetails.SettlementOption;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrganizationDetailsDto {

	private Long id;
	private String crExpiry;
	private String crNo;
	private String dateOfEst;
	private String estRemarks;
	private String merchantId;
	private String notificationEmail;
	private Long orgId;
	private String orgSector;
	private OrganizationType orgType;
	private UserSubType orgSubType;
	private String overseasBranch;
	private String paDeclaration;
	private String placeOfEst;
	private String vatRegNo;
	private String vatStatus;
	private String agentMobileNumber;
	private String averageExpectedTransactions;
	private String commissionType;
	private boolean digitalCapabilities;
	private boolean paymentNotifications;
	private String qcbMerchantIdentifier;
	private String referralCode;
	private String serviceOffering;
	private SettlementOption settlementOption;
	private String storeSettlement;
	private String landline;
	private String noOfBranches;
	private String businessCategory;
	private String ccEstablishmentNumber;
	private String ccExpiry;
	private String tradeName;
	private String merchantUrl;
	private String walletConfiguration;
	private String allowPaymentNotification;
	private String isAutoStoreClearance;
	private String storeClearanceFrequency;
	private Long cutOffBalance;
	private Boolean fundTransferBoCapabilities;
	private Boolean fundTransferApiCapabilities;
}
