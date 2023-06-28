package com.finnomo.mw.search.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.EventLockDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.LockingGridRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserLock implements SearchUserService {

	@Autowired
	private CustomerKycRepository customerKycRepository;
	@Autowired
	private LockingGridRepository lockingGridRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		CustomerKyc kyc = getKyc(profile, masterData);
		EventLockDataObject eventLock = null;
		if (kyc == null)
			kyc = customerKycRepository.findByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());

		if (kyc == null) {
			log.info("No KYC found found for customerId: {}", profile.getCustomerId());
			if(UserSubType.LEAD.equals(profile.getUserSubType())){
				eventLock = EventLockDataObject.builder().kycStatus(KYCLock.NA)
						.profileStatus(ProfileLock.INACTIVE_LEAD).txnStatus(TransactionLock.LOCKED_LEAD).build();
			}
		} else {
			eventLock = EventLockDataObject.builder().kycStatus(KYCLock.ACTIVE)
					.profileStatus(ProfileLock.ACTIVE).txnStatus(TransactionLock.UNLOCK).build();

			if (KycStatus.PENDING.equals(kyc.getKycStatus())) {
				eventLock.setKycStatus(KYCLock.PENDING);
				eventLock.setProfileStatus(ProfileLock.INACTIVE_KYCPENDING);
				eventLock.setTxnStatus(TransactionLock.LOCK_KYCPENDING);
			}

			if (KycStatus.FAILURE.equals(kyc.getKycStatus()) || KycStatus.REJECTED.equals(kyc.getKycStatus())) {
				eventLock.setKycStatus(KYCLock.INACTIVE);
				eventLock.setProfileStatus(ProfileLock.INACTIVE_KYCREJECT);
				eventLock.setTxnStatus(TransactionLock.LOCK_KYCREJECT);
			}
			
			if(kyc.isDeleted()) {
				eventLock.setKycStatus(KYCLock.INACTIVE);
				eventLock.setProfileStatus(ProfileLock.INACTIVE_DEREGISTER);
				eventLock.setTxnStatus(TransactionLock.LOCK_DEREGISTER);
			}

			List<LockingGrid> lockList = lockingGridRepository
					.findAllByCustomerIdOrderByCreationTimestampDesc(profile.getCustomerId());
			List<LockEventType> eventLst = new ArrayList<>();
			for (LockingGrid grid : lockList) {

				if (validateEventLock(eventLock, grid)) {
					eventLock.setKycStatus(grid.getKycLock());
					eventLock.setKycLockEvent(grid.getLockEventType());
				}
				if (validateProfileLock(eventLock, grid)) {
					eventLock.setProfileStatus(grid.getProfileLock());
					eventLock.setProfileLockEvent(grid.getLockEventType());
				}
				if (validateTxnLock(eventLock, grid)) {
					eventLock.setTxnStatus(grid.getTxnLock());
					eventLock.setTxnLockEvent(grid.getLockEventType());
				}

				if (validateKycLock(grid))
					eventLst.add(grid.getLockEventType());
			}
			eventLock.setLockList(eventLst);
			
		}	

		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			organizationSearchMasterDataObject.setOrgLockGrid(eventLock);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			customerSearchMasterDataObject.setCustomerLockGrid(eventLock);
		}
		log.info("Lock setted for customerId: ", profile.getCustomerId());
	}

	private CustomerKyc getKyc(CustomerProfile profile, SearchMasterDataObject masterData) {
		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			return organizationSearchMasterDataObject.getOrgKyc();
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			return customerSearchMasterDataObject.getCustomerKyc();
		}
	}

	private boolean validateEventLock(EventLockDataObject eventLock, LockingGrid grid) {
		return (eventLock.getKycLockEvent() == null)
				&& (grid.getKycLock() != KYCLock.ACTIVE || grid.getKycLock() != null);
	}

	private boolean validateProfileLock(EventLockDataObject eventLock, LockingGrid grid) {
		return (eventLock.getProfileLockEvent() == null)
				&& (grid.getProfileLock() != ProfileLock.ACTIVE || grid.getProfileLock() != null);
	}

	private boolean validateTxnLock(EventLockDataObject eventLock, LockingGrid grid) {
		return (eventLock.getTxnLockEvent() == null)
				&& (grid.getTxnLock() != TransactionLock.UNLOCK || grid.getTxnLock() != null);
	}

	private boolean validateKycLock(LockingGrid grid) {
		return (grid.getKycLock() != KYCLock.ACTIVE || grid.getKycLock() != null)
				|| (grid.getProfileLock() != ProfileLock.ACTIVE || grid.getProfileLock() != null)
				|| (grid.getTxnLock() != TransactionLock.UNLOCK || grid.getTxnLock() != null);
	}

}
