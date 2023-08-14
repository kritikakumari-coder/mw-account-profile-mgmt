package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.enums.BankServiceName;
import com.finnomo.mw.model.RestServiceConfig;

@Repository
public interface RestServiceConfigRepository extends JpaRepository<RestServiceConfig, Long>{

	RestServiceConfig findByServiceName(BankServiceName merchantPaymentLink);

}
