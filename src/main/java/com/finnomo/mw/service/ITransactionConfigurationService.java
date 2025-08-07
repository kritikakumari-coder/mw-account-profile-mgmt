package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;

public interface ITransactionConfigurationService {

    ResponseDTO findTransactionConfigurationsByType(String transactionType);

    ResponseDTO updateTransactionConfigurationsByType(TransactionConfigurationDTO transactionConfigurationDTO);

    ResponseDTO findById(Long id);

    ResponseDTO findTransactionsConfigurations(String transactionType);
}
