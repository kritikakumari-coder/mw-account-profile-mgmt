package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigDTO;

public interface ITransactionConfigurationService {

    ResponseDTO findTransactionConfigurationsByType(String transactionType);

    ResponseDTO updateTransactionConfigurationsByType(TransactionConfigDTO transactionConfigDTO);

    ResponseDTO findById(Long id);

    ResponseDTO findTransactionsConfigurations(String transactionType);
}
