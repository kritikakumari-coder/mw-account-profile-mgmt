package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class EventLockDataObject {

	private ProfileLock profileStatus;
	private KYCLock kycStatus;
	private TransactionLock txnStatus;
	private LockEventType kycLockEvent;
	private LockEventType profileLockEvent;
	private LockEventType txnLockEvent;
	
	private List<LockEventType> lockList;
}
