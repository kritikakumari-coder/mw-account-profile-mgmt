package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
public class ModuleNameDTO {

	List<TransactionType> moduleName;
	
	// internal - use
	private String minTxnAmount;
	private String maxTxnAmount;
	private String dailyDebitLimit;
	private String weeklyDebitLimit;
	private String monthlyDebitLimit;
}
