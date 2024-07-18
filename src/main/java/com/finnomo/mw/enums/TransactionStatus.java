package com.finnomo.mw.enums;


public enum TransactionStatus {
	PENDING, SUCCESS, FAILURE, ALL, INCOMPLETE, PENDING_PARKED, SUCCESS_PARKED, REVERSAL, SETTLEMENT_PENDING, REJECTED,
	UNKNOWN, COMMISSION_POSTING_PENDING, IN_PROCESS, REVERSAL_IN_PROCESS, IN_PROGRESS,
	FAILED, COMPLETE_FAILURE, SENT_TO_BANK("SENT TO BANK");
	
	private final String value;

    TransactionStatus(String value) {
        this.value = value;
    }

    TransactionStatus() {
        this.value = this.name();
    }

    public String getValue() {
        return value;
    }

    public static TransactionStatus fromValue(String value) {
        for (TransactionStatus status : TransactionStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("No enum constant with value " + value);
    }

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
