package com.finnomo.mw.dto;


import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserTypeDetailsForVelocity {

	private UserType userType;
	private UserSubType userSubType;
	
}
