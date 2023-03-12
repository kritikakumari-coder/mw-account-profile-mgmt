package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.model.RegulatoryRequest;

@Repository
public interface RegulatoryRequestRepository extends JpaRepository<RegulatoryRequest, Long> {

	RegulatoryRequest findFirstByCustomerIdAndModuleNameOrderByUpdateTimestamp(Long customerId, String moduleName);

	RegulatoryRequest findFirstByCustomerIdAndAction(Long customerId, ActionType registration);
}
