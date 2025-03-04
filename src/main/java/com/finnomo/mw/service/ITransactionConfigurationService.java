package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.TransactionConfiguration;
import org.springframework.transaction.annotation.Transactional;

public interface ITransactionConfigurationService {

    ResponseDTO findTransactionConfigurationsByType(String transactionType);

    @Transactional
    ResponseDTO updateTransactionConfigurationsByType(String transactionType, boolean isActive);

    ResponseDTO findById(Long id);
}
