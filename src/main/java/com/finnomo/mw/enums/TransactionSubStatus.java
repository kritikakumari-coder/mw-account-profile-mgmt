package com.finnomo.mw.enums;

public enum TransactionSubStatus {

	SUCCESS, AML_PENDING, AML_FAILED, AML_REJECTED, QCB_FAILED, QCB_REJECTED, BANK_PENDING, BANK_REJECTED, INTERNAL_FAILURE,
	VELOCITY_FAILURE, QCB_REFUND_PENDING, QCB_REFUND_REJECTED,AML_SUCCESS, DISPUTED, ATM_VALIDATE_SUCCESS, ATM_UPDATE_SUCCESS;

	public static TransactionSubStatus getTransactionSubStatus(String type) {
		TransactionSubStatus transactionSubStatus = null;
		for (TransactionSubStatus txnStatus : values()) {
			if (txnStatus.toString().equalsIgnoreCase(type)) {
				transactionSubStatus = txnStatus;
				break;
			}
		}
		return transactionSubStatus;
	}
}
