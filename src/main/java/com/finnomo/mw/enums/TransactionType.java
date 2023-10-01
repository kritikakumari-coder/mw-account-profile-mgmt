package com.finnomo.mw.enums;

import java.util.ArrayList;
import java.util.List;

import com.finnomo.mw.constants.ApplicationConstants;

//@ApiModel
public enum TransactionType {
	DIGITAL_PAYMENT, REGISTER_WALLET_USER, PEERTOPEER_TRANSFER, PEERTOMERCHANT_TRANSFER, RECHARGE_POSTPAID,
	RECHARGE_PREPAID, REMITTANCE, MONEY_TRANSFER, PEERTOBANK_TRANSFER, REQUEST_MONEY, RECEIVE_MONEY, DISPUTE,
	DISPUTE_REFUNDED, ADD_MONEY, REVERSAL, FRAUD_RECOVERY, STORE_CASHIN, STORE_CASHOUT, CUSTOMER_CASHIN,
	CUSTOMER_CASHOUT, BANK_CASHOUT, ORG_ADD_MONEY, ADD_MONEY_PREFUND, COMMISSION_SETTLEMENT, REMITTANCE_CB,
	REMITTANCE_GE, UNSETTLEDWALLET_CASHOUT, GOVT_BANK_TRANSFER, BANK_CASHOUT_REVERSAL, PERIODIC_REJECTED_CASHOUT,
	ATM_CASHIN, ATM_CASHOUT, UNSETTLED_REVERSAL_IMT, PEERTOBANK_TRANSFER_REVERSAL, PEER_TO_MERCHANT,
	PEER_TO_MERCHANT_REVERSAL, MERCHANT_TO_BANK, SALARY_DISBURSAL, TXN_REVERSAL, SALARY_REVERSAL, ATM_CASHIN_REVERSAL,
	ATM_CASHOUT_REVERSAL, REMITTANCE_REVERSAL, SEND_MONEY, PEERTOPEER_OUTWARD_TRANSFER, PEERTOPEER_INWARD_TRANSFER,
	PEERTOPEER_INWARD_TRANSFER_REVERSAL, PEERTOPEER_OUTWARD_TRANSFER_REVERSAL, PEERTOMERCHANT_OUTWARD_TRANSFER,
	PEERTOMERCHANT_INWARD_TRANSFER, DEBIT_SETTLEMENT, CREDIT_SETTLEMENT, OFFUS_PREFUNDING,
	PEERTOMERCHANT_OUTWARD_TRANSFER_REVERSAL, DIGITAL_PAYMENT_REVERSAL, ADD_MONEY_CREDIT_CARD, SSM_CUSTOMER_CASHIN,
	SSM_CUSTOMER_CASHIN_REVERSAL, MERCHANT_TO_MERCHANT, INTERNAL_STORE_CASHOUT, P2P_NONREG, P2P_NONREG_REVERSAL,
	P2P_REG, CUSTOMER_CASHIN_MERCHANT, MERCHANT_CASHIN_COMMISSION, CASHBACK, CASHBACK_REVERSAL, UTILITY_KARAWA, RECHARGE_POSTPAID_MERCHANT_COMMISSION;

	public static List<String> getTransactionTypeList() {
		List<String> txnTypeList = new ArrayList<>();

		for (TransactionType txnType : values())
			txnTypeList.add(txnType.toString());

		return txnTypeList;
	}

	public static String getAllTransactionType() {
		StringBuilder sb = new StringBuilder();

		for (TransactionType txnType : values())
			sb.append(txnType.toString());

		return sb.toString();
	}

	public static TransactionType getTransactionType(String type) {
		TransactionType transactionType = null;
		for (TransactionType txnType : values()) {
			if (txnType.toString().equalsIgnoreCase(type)) {
				transactionType = txnType;
				break;
			}
		}
		return transactionType;
	}

	public static String getPurposeOfTransaction(TransactionType transactionType) {

		if (transactionType.equals(TransactionType.PEERTOPEER_TRANSFER))
			return ApplicationConstants.P2P_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.CUSTOMER_CASHIN))
			return ApplicationConstants.CICO_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.CUSTOMER_CASHOUT))
			return ApplicationConstants.CICO_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.STORE_CASHIN))
			return ApplicationConstants.CICO_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.STORE_CASHOUT))
			return ApplicationConstants.CICO_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.REMITTANCE))
			return ApplicationConstants.GE_COMMISSION_SETTLEMENT;
		else if (transactionType.equals(TransactionType.ADD_MONEY))
			return ApplicationConstants.ADD_MONEY_COMMISSION_SETTLEMENT;

		return null;
	}

}