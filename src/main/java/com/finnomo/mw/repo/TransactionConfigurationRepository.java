package com.finnomo.mw.repo;

import com.finnomo.mw.model.TransactionConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionConfigurationRepository extends JpaRepository<TransactionConfigurationEntity, Long>{

    @Query("SELECT tc FROM TransactionConfiguration tc WHERE tc.transactionType = :transactionType")
   Optional<TransactionConfigurationEntity> findByTransactionType(@Param("transactionType") String transactionType);

    @Modifying
    @Transactional
    @Query("UPDATE TransactionConfiguration tc SET tc.isActive = :isActive WHERE tc.id = :id")
    int updateIsActiveById(@Param("isActive") boolean isActive, @Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE TransactionConfiguration tc SET tc.isActive = :isActive WHERE tc.transactionType = :transactionType")
    int updateIsActiveByTransactionType(@Param("isActive") boolean isActive, @Param("transactionType") String transactionType);

    @Query("SELECT tc FROM TransactionConfiguration tc")
    List<TransactionConfigurationEntity> findAllTransactionsConfigurations();
}