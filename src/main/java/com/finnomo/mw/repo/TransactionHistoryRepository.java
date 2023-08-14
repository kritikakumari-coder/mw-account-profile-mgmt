package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.stereotype.Component;

import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionStatus;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TransactionHistoryRepository {
	
	public List<TransactionHistoryDTO> findAllByMerchantPaymentCodeAndTransactionStatusAndTransactionActionOrderByTransactionDateTimeDesc(
			String paymentCode, TransactionStatus txnStatus, TransactionAction action) {
		// TODO Auto-generated method stub
		return null;
	}

}
