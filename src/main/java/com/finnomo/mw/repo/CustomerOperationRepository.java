package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.CustomerOperationLogging;

/**
 * @author sagar.kalra
 */

public interface CustomerOperationRepository extends JpaRepository<CustomerOperationLogging, Long> {

}
