package com.finnomo.mw.model;

import java.sql.Timestamp;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import org.hibernate.annotations.UpdateTimestamp;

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
public class ModuleMaster {

	public enum ValidationType {
		OTP, NON_OTP
	}

	
	private Long moduleMasterId;
	private String moduleName;
	private List<ModuleStepMaster> moduleSteps;
	private Boolean isDisabled;
	private Boolean isAutoDisabled;
	private Timestamp autoDisabledTimestamp;

	@Column(name = "disabled_date_time")
	private Timestamp disabledTimestamp;

	@UpdateTimestamp
	@Column(name = "updated_date_time")
	private Timestamp updatedTimestamp;

	@Enumerated(EnumType.STRING)
	@Column(name = "validation_type")
	private ValidationType validationType;

}
