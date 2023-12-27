package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.model.OrgCommission.CommssionType;
import com.finnomo.mw.model.OrgCommission.TxnType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrgCommissionDTO {

	@JsonProperty(value = "id")
	private Long id;

	@JsonProperty(value = "txnType")
	private TxnType txnType;

	@JsonProperty(value = "slabStart")
	private Double slabStart;

	@JsonProperty(value = "slabEnd")
	private Double slabEnd;

	@JsonProperty(value = "commissionType")
	private CommssionType commissionType;

	@JsonProperty(value = "commissionValue")
	private Double commissionValue;

	@JsonProperty(value = "commissionValueFlat")
	private Double commissionValueFlat;

	@JsonProperty(value = "orgCode")
	private String orgCode;

	@JsonProperty(value = "commissionSource")
	private String commissionSource;
	
	private Double merchantCommissionValue;
	private Double merchantCommissionValueFlat;
	private String txnSubType;
}
