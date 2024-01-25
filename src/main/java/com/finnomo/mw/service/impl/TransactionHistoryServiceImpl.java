package com.finnomo.mw.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.repo.TransactionHistoryRepository;
import com.finnomo.mw.service.TransactionHistoryService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

	@Autowired
	private TransactionHistoryRepository transactionHistoryRepository;

	@Override
	public TransactionHistoryDTO fetchLastTransactionHistory(Long customerId) {

		try {
			return transactionHistoryRepository.findFirstByCustomerIdOrderByTransactionDateTimeDesc(customerId);
		} catch (Exception e) {
			log.info("Error while fetching latest transaction history : {} ", e.getMessage());
			return null;
		}
	}

	@Override
	public TransactionHistoryDTO fetchLastTransactionHistory(Long customerId, TransactionType txnType) {

		try {
			return transactionHistoryRepository
					.findFirstByCustomerIdAndTransactionTypeOrderByTransactionDateTimeDesc(customerId, txnType);
		} catch (Exception e) {
			log.info("Error while fetching latest transaction history with txn type {} ,customerId:{}, error: {} ",
					txnType, customerId, e.getMessage());
			return null;
		}
	}

}