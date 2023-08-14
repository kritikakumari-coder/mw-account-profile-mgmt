package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.AMLResponseStatus;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.QCBStatus;
import com.finnomo.mw.enums.SettlementStatus;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionStatus;
import com.finnomo.mw.enums.TransactionSubStatus;
import com.finnomo.mw.enums.TransactionSubType;
import com.finnomo.mw.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class TransactionHistoryDTO {
	
	private Long transactionHistoryId;

	private Long requestId;

	private Long customerId;

	private String transactionId;

	private Double transactionAmount;

	private TransactionType transactionType;

	private TransactionStatus transactionStatus;

	private TransactionStatus creditStatus;

	private TransactionStatus debitStatus;

	private String purposeOfTransaction;

	private TransactionSubType transactionSubType;

	private TransactionSubStatus transactionSubStatus;

	private TransactionAction transactionAction;

	private String transactionStatusRemarks;

	private Double customerClosingBalance;

	private Double transactionComission;

	private Double transactionFee;

	private Double transactionTax;

	private Double transactionTotalAmount;

	private Timestamp transactionDateTime;

	private Timestamp updatedTimestamp;

	private Boolean favTxn;

	private Double vodafoneComission;

	private Double vendorComission;

	private String vodaSettlementId;

	private SettlementStatus vodaSettlementStatus;

	Timestamp vodaSettlementTimestamp;

	private String vendorSettlementId;

	private SettlementStatus vendorSettlementStatus;

	Timestamp settlementTimestamp;

	private Boolean isOTPVerified;

	private String bankCommSettlementRef;

	private String vodaCommSettlementRef;

	private String fxGainExchangeRate;

	private Double fxGainAmount;

	private Double fxGainVodafoneCommission;

	private Double fxGainVendorCommission;

	private String fxCurrency;

	private Double costEquivalentAmount;

	private Double taxCharge;

	private String ticketNum;

	private String customerTrustedDeviceid;

	private String deviceLocation;

	private String reversalTicketNum;

	private String cashPickupPin;

	private Boolean isDeregistered;

	private String merchantPaymentCode;

	private String transactionRemarks;

	private String transactionResponseCode;

	private String transactionResponseDescription;

	private Timestamp transactionStatusDateTime;

	private String referenceNum;

	private String nar1ReferenceNum;

	private String nar2ReferenceNum;

	private String nar3ReferenceNum;

	private String nar4ReferenceNum;

	private String nar5ReferenceNum;

	private String nar6ReferenceNum;

	private String nar7ReferenceNum;

	private String nar8ReferenceNum;

	private String nar9ReferenceNum;

	private String nar10ReferenceNum;

	private Channel channel;

	private String payerAccountNumber;

	private String payerMobileNo;

	// payer-payee

	private Long payerWalletId;

	private Long payerCustomerId;

	private String payerName;

	private String payerMobileNumber;

	private String payerBankName;

	private String payerBankCode;

	private String payerCountryName;

	private String payerAliasName;

	private Long payeeCustomerId;

	private Long payeeWalletId;

	private String payeeAccountNumber;

	private String payeeName;

	private String payeeCountryName;

	private String payeeMobileNum;

	private String payeeBankName;

	private String payeeBankCode;

	private Double payeeAmount;

	private String payeeBranchCode;

	private String payeeBranchName;

	private String parentTransactionId;
	 
	private AMLResponseStatus amlStatus;
	 
	private QCBStatus qcbStatus;
 
	private Timestamp amlCheckDateTime;
	 
	private Timestamp qcbCheckDateTime;
 
	private String customerComment;
	 
	private Long cashbackId;
	

}
