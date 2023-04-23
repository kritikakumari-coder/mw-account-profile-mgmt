package com.finnomo.mw.enums;

public enum KycStatus {
	SUCCESS, PENDING, FAILURE, REJECTED, INITIATED ,APPROVED;
	
	public static KycStatus getKYCStatus(String status) {
		
		KycStatus kycStatus = null;
		for (KycStatus kycStatusValue : values()) {
			if (kycStatusValue.toString().equalsIgnoreCase(status)) {
				kycStatus = kycStatusValue;
				break;
			}
		}
		return kycStatus;
	}
	
	public static KycStatus getKYCDisplayValue(KycStatus kycStatus) {
		if(kycStatus==null || kycStatus.equals(KycStatus.PENDING)) {
			return KycStatus.PENDING;
		}else if(kycStatus.equals(KycStatus.SUCCESS)) {
			return KycStatus.APPROVED;
		}else if(kycStatus.equals(KycStatus.INITIATED)) {
			return KycStatus.INITIATED;
		}else {
			return KycStatus.REJECTED;
		}
	}
}
