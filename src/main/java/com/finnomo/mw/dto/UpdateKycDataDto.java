package com.finnomo.mw.dto;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.UserType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateKycDataDto extends AgentActionDto {

	private Long kycId;
	private KycStatus kycStatusType;
	
	private UserType userType;
}
