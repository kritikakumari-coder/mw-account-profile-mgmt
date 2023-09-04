package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockGridHistory;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.repo.LockingGridHistoryRepository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LockingService {
	@Autowired
	private LockingGridHistoryRepository lockGridHistoryRepository;
	@Autowired
	private LockingGridRepository lockGridRepository;

	@Autowired
	private AmlCallService amlCallService;
	@Autowired
	private EventLockService eventLockService;
	
	public void unlockByEvent(HttpServletRequest request, Long requestId, Long customerId, LockEventType unlockType, KycStatus oldKycStatus, KycStatus newKycStatus) {

		try {
			ProfileLock oldProfileStatus = eventLockService.getProfileStatus(null, Utility.getRequestId(request), customerId, oldKycStatus, null);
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
			
			ProfileLock newProfileStatus = eventLockService.getProfileStatus(null, Utility.getRequestId(request), customerId, newKycStatus, unlockType);
			// CR121 changes
			log.info("getProfileStatus generates oldKycStatus : {}, newKycStatus : {}", oldProfileStatus, newProfileStatus);
			if (!oldProfileStatus.equals(newProfileStatus)) {
				log.info("RequestId:{}, customerId : {},AML hit with new profile status :: {} Started", Utility.getRequestId(request),
						customerId, newProfileStatus);
				amlCallService.sendStatusChangeAmlNotification(request, Utility.getRequestId(request), customerId, newProfileStatus.name());
				log.info("RequestId:{}, customerId : {},AML hit with new profile status :: {} Ended", Utility.getRequestId(request),
						customerId, newProfileStatus);
			}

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
