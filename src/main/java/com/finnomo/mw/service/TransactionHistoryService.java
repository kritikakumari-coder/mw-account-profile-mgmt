package com.finnomo.mw.service;

import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.enums.TransactionType;

public interface TransactionHistoryService {

	TransactionHistoryDTO fetchLastTransactionHistory(Long customerId);

	TransactionHistoryDTO fetchLastTransactionHistory(Long customerId, TransactionType txnType);
}