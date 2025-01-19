package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.OrganizationType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.model.OrganizationDetails.SettlementOption;
import com.finnomo.mw.model.OrganizationDetails.WalletConfiguration;

import lombok.Getter;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
public class SearchOrganizationDetailDto {

	private String crExpiry;
	private String crNo;
	private Timestamp creationDateTime;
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
	Timestamp updateTimestamp;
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
	private WalletConfiguration walletConfiguration;
	private boolean allowPaymentNotification;
	private String isAutoStoreClearance;
	private String storeClearanceFrequency;
	private Double cutoffBalance;
	private String organizationNotificationUrl;

	private Long merchantFormImageId;
	private Long profileImageId;
	
	private String longitude;
	private String latitude;
	private Boolean isNotificationEnabled;
	private String appLanguage;
	private Boolean fundTransferBoCapabilities;
	private Boolean fundTransferApiCapabilities;

}
