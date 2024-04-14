package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.BankVendorName;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiConfig {

	private Long id;
	
	private Channel channel;

	private String url;
	
	private ActionType type;

	private String module;
	
	private Boolean isActive;

	private String routeKey;

	private String sourceSystem;

	private String campaignName;

	private String clientId;

	private String password;

	private String username;

	private String escrowAccount;

	private String commisionAccount;

	private String prefundedAccount;

	private String imtAccount;

	private String corporateCode;

	
	private BankVendorName serviceVendor;

	
	private TransactionType transactionType;

	
	private Timestamp creationDateTime;

	
	private Timestamp updateTimestamp;

	private boolean isEncrypted;

}