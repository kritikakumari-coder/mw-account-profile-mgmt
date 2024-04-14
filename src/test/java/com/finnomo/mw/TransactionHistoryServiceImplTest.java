package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.repo.TransactionHistoryRepository;
import com.finnomo.mw.service.impl.TransactionHistoryServiceImpl;

class TransactionHistoryServiceImplTest {

    @InjectMocks
    private TransactionHistoryServiceImpl transactionHistoryService;

    @Mock
    private TransactionHistoryRepository transactionHistoryRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void fetchLastTransactionHistory_ShouldReturnTransactionHistoryDTO() {
        // Arrange
        Long customerId = 123L;
        TransactionHistoryDTO expectedTransactionHistory = new TransactionHistoryDTO();
        when(transactionHistoryRepository.findFirstByCustomerIdOrderByTransactionDateTimeDesc(customerId))
                .thenReturn(expectedTransactionHistory);

        // Act
        TransactionHistoryDTO actualTransactionHistory = transactionHistoryService.fetchLastTransactionHistory(customerId);

        // Assert
        assertEquals(expectedTransactionHistory, actualTransactionHistory);
        verify(transactionHistoryRepository).findFirstByCustomerIdOrderByTransactionDateTimeDesc(customerId);
    }

    @Test
    void fetchLastTransactionHistory_WithTransactionType_ShouldReturnTransactionHistoryDTO() {
        // Arrange
        Long customerId = 123L;
        TransactionType txnType = TransactionType.PEER_TO_MERCHANT;
        TransactionHistoryDTO expectedTransactionHistory = new TransactionHistoryDTO();
        when(transactionHistoryRepository.findFirstByCustomerIdAndTransactionTypeOrderByTransactionDateTimeDesc(customerId, txnType))
                .thenReturn(expectedTransactionHistory);

        // Act
        TransactionHistoryDTO actualTransactionHistory = transactionHistoryService.fetchLastTransactionHistory(customerId, txnType);

        // Assert
        assertEquals(expectedTransactionHistory, actualTransactionHistory);
        verify(transactionHistoryRepository).findFirstByCustomerIdAndTransactionTypeOrderByTransactionDateTimeDesc(customerId, txnType);
    }
}