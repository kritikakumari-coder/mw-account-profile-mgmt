package com.finnomo.mw.dto;

import com.finnomo.mw.model.LockStatusMapping.LockStatusMapType;
import com.finnomo.mw.model.LockStatusMapping.LockStatusType;

import lombok.Data;

@Data
public class SearchLockStatusDTO {
	
	//request from FE
	private String mobile;
	private String customerId;
	private String userType; 	//customer, organization, store, agent

	// BE personal use
	private LockStatusMapType statusType;
	private LockStatusType lockStatusType;
	private String lockDescription;
	private String markedBy;
	private String loginAllowed;
	private String profileEditAllowed;
	private String kycType;
	private String accountStatus;
	private String amlVerificationMatchName;
	private String amlStatus;
	private String transactionStatus;
	private String qcbStatus;
	private String kycStatus;
	private String remarks; 
	
}
