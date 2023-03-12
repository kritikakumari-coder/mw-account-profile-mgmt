package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ThirdPartyStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegulatoryRequestDTO {

	private String moduleName;

	private Long customerId;

	private ActionType action;

	private ThirdPartyStatus status;

	private Long requestId;

	private String dtoType;

	private Integer retryCounter;

	private String dtoData;
	private String transactionId;
}
