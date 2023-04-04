package com.finnomo.mw.service;

import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockGridHistory;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.AMLLock;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.repo.LockingGridHistoryRepository;
import com.finnomo.mw.repo.LockingGridRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class EventLockService {

	@Autowired
	private LockingGridRepository lockGridRepository;

	@Autowired
	private LockingGridHistoryRepository lockingGridHistoryRepository;

	public void lockByEvent(Long requestId, Long customerId, LockEventType lockType) {

		try {
			log.info("RequestId:{}, insertGridLock started", requestId);

			LockingGrid lockGrid = LockingGrid.builder().amlLock(AMLLock.getAmlLock(lockType)).customerId(customerId)
					.kycLock(KYCLock.getKycLock(lockType)).lockEventType(lockType).mobileNumber(null)
					.profileLock(ProfileLock.getProfileLock(lockType)).txnLock(TransactionLock.getTxnLock(lockType))
					.build();
			log.info("RequestId:{}, insertGridLock updated lockGrid:{}", requestId, lockGrid);

			lockGridRepository.saveAndFlush(lockGrid);
			log.info("RequestId:{}, insertGridLock completed", requestId);

		} catch (Exception e) {
			log.error("RequestId:{}, insertGridLock Error:{}", requestId, e);
		}
	}

	public void unlockByEvent(Long customerId, LockEventType unlockType) {

		try {
			log.info("unlockGrid started:{} & {}", customerId, unlockType);

			List<LockingGrid> lockGrids = lockGridRepository.findAllByCustomerIdAndLockEventType(customerId,
					LockEventType.getLockEventFromUnockEvent(unlockType));
			log.info("unlockGrid, lockGrid:{}", lockGrids);

			if (!CollectionUtils.isEmpty(lockGrids)) {
				lockGrids.forEach(this::archiveLockingEvent);
				lockGridRepository.deleteAll(lockGrids);
			}

			log.info("unlockGrid completed");

		} catch (Exception e) {
			log.error("unlockGrid Error:{}", e);
		}
	}

	private void archiveLockingEvent(LockingGrid lockGrid) {
		LockGridHistory gridHistory = LockGridHistory.builder().amlLock(lockGrid.getAmlLock())
				.customerId(lockGrid.getCustomerId()).kycLock(lockGrid.getKycLock())
				.lockEventType(lockGrid.getLockEventType()).mobileNumber(lockGrid.getMobileNumber())
				.profileLock(lockGrid.getProfileLock()).txnLock(lockGrid.getTxnLock())
				.creationTimestamp(lockGrid.getCreationTimestamp()).build();
		lockingGridHistoryRepository.saveAndFlush(gridHistory);
	}

}
