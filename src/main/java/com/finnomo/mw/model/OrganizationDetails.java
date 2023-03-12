package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.OrganizationType;
import com.finnomo.mw.enums.UserSubType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrganizationDetails {

	public enum SettlementOption {
		MONTHLY, WEEKLY, DAILY, MANUAL;

		public static String getEndDate(String s) {

			for (SettlementOption option : values())
				if (option.name().equalsIgnoreCase(s)) {
					switch (option) {
					case MONTHLY:
						return "Every first of the month.";
					case WEEKLY:
						return "Every sunday of the week.";
					case DAILY:
						return "Every day.";
					case MANUAL:
						return "Manual settlement.";
					default:
						return "No Settlement Option value found";
					}
				}
			return null;
		}
	}

	public enum WalletConfiguration {
		SINGLE, MULTIPLE
	}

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
	@JsonIgnore
	Timestamp creationDateTime;
	@JsonIgnore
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
	private String autoStoreClearance;
	private String storeClearanceFrequency;
	private Double cutoffBalance;

}
