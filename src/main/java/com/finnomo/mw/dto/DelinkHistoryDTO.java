package com.finnomo.mw.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DelinkHistoryDTO {

	private Long id;

	private String newMobile;

	private String newResidentId;

	private String oldMobile;

	private String oldResidentId;

	private Long customerId;

	private Boolean isClaimed;

	private Long agentLevelDataId;

	private Timestamp createTimeStamp;

	private Timestamp updateTimestamp;
}