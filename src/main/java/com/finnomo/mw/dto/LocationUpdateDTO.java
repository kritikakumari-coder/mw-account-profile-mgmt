package com.finnomo.mw.dto;

import com.finnomo.mw.enums.UserType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationUpdateDTO {

	private UserType userType;
	
	private String id;
	
	private String ip;
	
	private String deviceId;
	
	private String lastLongitude;
	
	private String lastLatitude;
}
