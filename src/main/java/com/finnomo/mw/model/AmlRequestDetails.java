package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.model.ApiConfig.ApiType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class AmlRequestDetails implements Serializable {

	private static final long serialVersionUID = 6296355849952269040L;

	public enum AmlResponseStatus {
		INPROCESS, REJECT, HOLD, CLEAN, PENDING, TIMEOUT, AML_EXCEPTION, FAILED, DATA_NOT_FOUND, PERIODIC_REJECT
	}

	public enum BeneficiaryType {
		IMT, LocalBank, BankCashout
	}

	private Long id;
	private Long customerId;
	private ApiType amlAction;
	private String amlCode;
	private AmlResponseStatus amlStatus;
	private String amlMessage;
	private List<AmlSubStatusRecords> amlSubStatusRecords;
	private String alertId;
	private String referenceId;
	private BeneficiaryType beneficiaryType;
	private Long requestId;
	private Integer retryCounter;
	private Boolean isRfiResubmit;
	private Boolean rfiFlag;
	@JsonIgnore
	private Timestamp creationTimestamp;
	@JsonIgnore
	private Timestamp updateTimestamp;
}