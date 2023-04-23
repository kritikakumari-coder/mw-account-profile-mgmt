package com.finnomo.mw.dto;

import java.util.HashMap;

import com.finnomo.mw.enums.LanguagesEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailNotificationWrapper {

	private Long requestId;
	private String keyCode;
	private String email;
	private LanguagesEnum language;
	private HashMap<String, String> parameterMap;
}