package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockingGrid;

/**
 * @author biswa.sahoo
 */

public interface LockingGridRepository extends JpaRepository<LockingGrid, Long> {

	public List<LockingGrid> findAllByCustomerIdOrderByCreationTimestampDesc(Long customerId);

	List<LockingGrid> findAllByCustomerIdAndLockEventType(Long customerId, LockEventType lockEventFromUnockEvent);

}