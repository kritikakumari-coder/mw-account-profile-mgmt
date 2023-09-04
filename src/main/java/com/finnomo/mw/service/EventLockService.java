package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.LockGridHistory;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.AMLLock;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.LockingGridHistoryRepository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class EventLockService {

	@Autowired
	private LockingGridRepository lockGridRepository;

	@Autowired
	private LockingGridHistoryRepository lockingGridHistoryRepository;
	
	@Autowired
	private AmlCallService amlCallService;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private CustomerKycRepository customerKycRepository;

	public void lockByEvent(HttpServletRequest request, Long requestId, Long customerId, LockEventType lockType, KycStatus oldKycStatus, KycStatus newKycStatus) {

		try {
			log.info("RequestId:{}, insertGridLock started", requestId);
			ProfileLock oldProfileStatus = getProfileStatus(null, requestId, customerId, oldKycStatus, null);

			LockingGrid lockGrid = LockingGrid.builder().amlLock(AMLLock.getAmlLock(lockType)).customerId(customerId)
					.kycLock(KYCLock.getKycLock(lockType)).lockEventType(lockType).mobileNumber(null)
					.profileLock(ProfileLock.getProfileLock(lockType)).txnLock(TransactionLock.getTxnLock(lockType))
					.build();
			log.info("RequestId:{}, insertGridLock updated lockGrid:{}", requestId, lockGrid);

			lockGridRepository.saveAndFlush(lockGrid);
			log.info("RequestId:{}, insertGridLock completed", requestId);
			
			// CR121 changes
			ProfileLock newProfileStatus = getProfileStatus(null, requestId, customerId, newKycStatus, lockType);
			log.info("getProfileStatus generates oldKycStatus : {}, newKycStatus : {}", oldProfileStatus, newProfileStatus);
			if (LockEventType.DEREGISTER.equals(lockType) || !newProfileStatus.equals(oldProfileStatus)) {
				log.info("RequestId:{}, customerId : {},AML hit with new profile status :: {} Started", requestId,
						customerId, newProfileStatus);
				amlCallService.sendStatusChangeAmlNotification(request, requestId, customerId, newProfileStatus.name());
				log.info("RequestId:{}, customerId : {},AML hit with new profile status :: {} Ended", requestId,
						customerId, newProfileStatus);
			}

		} catch (Exception e) {
			log.error("RequestId:{}, insertGridLock Error:{}", requestId, e);
		}
	}

	public void unlockByEvent(HttpServletRequest request, Long customerId, LockEventType unlockType, KycStatus oldKycStatus, KycStatus newKycStatus) {

		try {
			ProfileLock oldProfileStatus = getProfileStatus(null, Utility.getRequestId(request), customerId, oldKycStatus, null);
			log.info("unlockGrid started:{} & {}", customerId, unlockType);

			List<LockingGrid> lockGrids = lockGridRepository.findAllByCustomerIdAndLockEventType(customerId,
					LockEventType.getLockEventFromUnockEvent(unlockType));
			log.info("unlockGrid, lockGrid:{}", lockGrids);

			if (!CollectionUtils.isEmpty(lockGrids)) {
				lockGrids.forEach(this::archiveLockingEvent);
				lockGridRepository.deleteAll(lockGrids);
			}

			log.info("unlockGrid completed");
			
			ProfileLock newProfileStatus = getProfileStatus(null, Utility.getRequestId(request), customerId, newKycStatus, unlockType);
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

	public ProfileLock getProfileStatus(String api, Long requestId, Long customerId, KycStatus kycStatus, LockEventType lockEventType) {
	    try {
	        log.info(LoggerConstants.LOG_PREFIX + " getProfileStatus method STARTED for lockEventType :{}", api, requestId, customerId, lockEventType);
	        ProfileLock profileStatus = ProfileLock.ACTIVE;
	        CustomerProfile customerProfile = customerProfileRepository.findByCustomerId(customerId);
	        
	        if (customerProfile == null || Boolean.TRUE.equals(customerProfile.getIsDeleted())) {
	            return ProfileLock.DEREGISTERED;
	        }
	        
	        if (kycStatus == null) {
	            CustomerKyc kycInstance = customerKycRepository.findFirstByCustomerIdOrderByCreationDateTimeDesc(customerId);
	            if (kycInstance != null && KycStatus.PENDING.equals(kycInstance.getKycStatus())) {
	                profileStatus = ProfileLock.INACTIVE_KYCPENDING;
	            }
	        } else if (KycStatus.PENDING.equals(kycStatus)) {
	            profileStatus = ProfileLock.INACTIVE_KYCPENDING;
	        }

	        List<LockingGrid> lockList = lockGridRepository.findAllByCustomerIdOrderByCreationTimestampDesc(customerId);
	        for (LockingGrid grid : lockList) {
	            if (grid.getProfileLock() != null && grid.getProfileLock() != ProfileLock.ACTIVE) {
	                profileStatus = grid.getProfileLock();
	                break;
	            }
	        }
	        
	        log.info(LoggerConstants.LOG_PREFIX + " Profile final status :: {}", api, requestId, customerId, profileStatus);
	        return profileStatus;
	    } catch (Exception e) {
	        log.error(LoggerConstants.LOG_PREFIX + ", Errors while processing getProfileStatus method. Exception {}", api, requestId, customerId, e.getMessage());
	        return null;
	    }
	}

}
