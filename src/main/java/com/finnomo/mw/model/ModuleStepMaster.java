package com.finnomo.mw.model;

import java.sql.Timestamp;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class ModuleStepMaster {
	
	
	private Long moduleStepId;
	private ModuleMaster module;
	private String stepName;
	private boolean stepRequired;
	private boolean isTxnCodeRequired;
	private String stepCondition;
	private int stepSequence;
	private String uri;
	private Integer lockingPeriod;
	private Integer maxAllowedFailedAttempt;
	private Timestamp creationTime;
	

}
