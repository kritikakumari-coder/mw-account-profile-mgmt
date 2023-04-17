package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.WalletData;

@Repository
public interface WalletDataRepository extends JpaRepository<WalletData, Long> {

	WalletData findByCustomerId(Long customerId);

}
