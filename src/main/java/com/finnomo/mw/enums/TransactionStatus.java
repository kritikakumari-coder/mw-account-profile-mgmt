package com.finnomo.mw.enums;


public enum TransactionStatus {
	PENDING, SUCCESS, FAILURE, ALL, INCOMPLETE, PENDING_PARKED, SUCCESS_PARKED, REVERSAL, SETTLEMENT_PENDING, REJECTED,
	UNKNOWN, COMMISSION_POSTING_PENDING, IN_PROCESS, REVERSAL_IN_PROCESS, IN_PROGRESS;

	public static TransactionStatus getTransactionStatus(String type) {
		TransactionStatus transactionStatus = null;
		for (TransactionStatus txnStatus : values()) {
			if (txnStatus.toString().equalsIgnoreCase(type)) {
				transactionStatus = txnStatus;
				break;
			}
		}
		return transactionStatus;
	}

}
