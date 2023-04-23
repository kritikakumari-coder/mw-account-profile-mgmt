package com.finnomo.mw.dto;

import java.util.Map;

import com.finnomo.mw.enums.AccountType;
import com.finnomo.mw.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProfileUpdateDTO {

	private Long customerId;
	private Language language;
	private Boolean isNotificationEnabled;
	private String sourceOfFunds;
	private Map<String, Object> address;
	private Boolean isTxnEmailNotificationEnabled;
	private AccountType accountType;
	
}
