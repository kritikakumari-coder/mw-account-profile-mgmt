package com.finnomo.mw.enums;


public enum TransactionAction {
	CREDIT,DEBIT;
	
	public static TransactionAction getTransactionAction(String type) {
		TransactionAction transactionAction = null;
		for (TransactionAction action : values()) {
			if (action.toString().equalsIgnoreCase(type)) {
				transactionAction = action;
				break;
			}
		}
		return transactionAction;
	}

}
