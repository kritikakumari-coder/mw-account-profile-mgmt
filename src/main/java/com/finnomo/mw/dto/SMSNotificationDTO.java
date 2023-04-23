package com.finnomo.mw.dto;

import java.util.HashMap;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SMSNotificationDTO {
	
	private Long requestId;
	private String text;
	private String mobileNum;
	private String organization;
	private HashMap<String, String> parameterMap;
}
