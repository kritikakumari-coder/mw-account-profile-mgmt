package com.finnomo.mw.repo;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.model.MWLockingGrid;

public interface MWLockingGridRepository extends JpaRepository<MWLockingGrid, Long> {

	MWLockingGrid findFirstByCustomerId(Long customerId);

	MWLockingGrid findFirstByCustomerIdAndLockEventType(Long customerId, LockEventType lockType);

	List<MWLockingGrid> findAllByCustomerIdOrderByCreationTimestampDesc(Long customerId);

	MWLockingGrid findFirstByCustomerIdAndProfileLockNotOrderByCreationTimestampDesc(Long customerId, ProfileLock active);

	MWLockingGrid findFirstByCustomerIdAndKycLockNotOrderByCreationTimestampDesc(Long customerId, KYCLock active);

	MWLockingGrid findFirstByCustomerIdAndTxnLockNotOrderByCreationTimestampDesc(Long customerId, TransactionLock active);

	MWLockingGrid findFirstByCustomerIdAndProfileLock(Long customerId, ProfileLock profileLock);

	MWLockingGrid findFirstByCustomerIdAndKycLock(Long customerId, KYCLock kycLock);

	MWLockingGrid findFirstByCustomerIdAndTxnLock(Long customerId, TransactionLock txnLock);

	List<MWLockingGrid> findAllByLockEventTypeAndCreationTimestampLessThan(LockEventType temporaryLockType,
			Timestamp fifteenMinuteStamp);

	List<MWLockingGrid> findAllByCustomerIdAndLockEventType(Long customerId, LockEventType lockEventFromUnockEvent);

	List<MWLockingGrid> findAllByCustomerId(Long customerId);

	MWLockingGrid findFirstByCustomerIdOrderByUpdateTimestampDesc(Long customerId);
}
