package com.finnomo.mw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockGridHistory;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.repo.LockingGridHistoryRepository;
import com.finnomo.mw.repo.LockingGridRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LockingService {
	@Autowired
	private LockingGridHistoryRepository lockGridHistoryRepository;
	@Autowired
	private LockingGridRepository lockGridRepository;

	public void unlockByEvent(Long requestId, Long customerId, LockEventType unlockType) {

		try {
			log.info("RequestId:{}, unlockGrid started:{} & {}", requestId, customerId, unlockType);

			List<LockingGrid> lockGrid = findAllByCustomerIdAndLockEventType(customerId,
					LockEventType.getLockEventFromUnockEvent(unlockType));
			log.info("RequestId:{}, unlockGrid, lockGrid:{}", requestId, lockGrid);

			for (LockingGrid grid : lockGrid) {
				archiveLockingEvent(requestId, grid);
			}

			if (!lockGrid.isEmpty())
				lockGridRepository.deleteAll(lockGrid);

			log.info("RequestId:{}, unlockGrid completed", requestId);

		} catch (Exception e) {
			log.error("RequestId:{}, unlockGrid Error:{}", requestId, e);
		}
	}

	public List<LockingGrid> findAllByCustomerIdAndLockEventType(Long customerId,
			LockEventType lockEventFromUnockEvent) {

		return lockGridRepository.findAllByCustomerIdAndLockEventType(customerId, lockEventFromUnockEvent);
	}

	public void archiveLockingEvent(Long requestId, LockingGrid lockGrid) {

		try {
			log.info("RequestId:{}, archiveLockingGrid Started", requestId);
			LockGridHistory gridHistory = LockGridHistory.builder().amlLock(lockGrid.getAmlLock())
					.customerId(lockGrid.getCustomerId()).kycLock(lockGrid.getKycLock())
					.lockEventType(lockGrid.getLockEventType()).mobileNumber(lockGrid.getMobileNumber())
					.profileLock(lockGrid.getProfileLock()).txnLock(lockGrid.getTxnLock())
					.creationTimestamp(lockGrid.getCreationTimestamp()).build();
			lockGridHistoryRepository.saveAndFlush(gridHistory);
			log.info("RequestId:{}, archiveLockingGrid Completed", requestId);
		} catch (Exception e) {
			log.info("RequestId:{}, archiveLockingGrid Error:{}", requestId, e);
		}

	}

}
