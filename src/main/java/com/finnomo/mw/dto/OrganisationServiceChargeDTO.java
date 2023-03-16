package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.model.OrgCommission.CommssionType;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@ApiModel
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganisationServiceChargeDTO implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@ApiModelProperty(value = "startRange", required = false)
	private Double startRange;
	@ApiModelProperty(value = "endRange", required = false)
	private Double endRange;
	@ApiModelProperty(value = "vodafoneComm", required = false)
	private Double vodafoneComm;
	@ApiModelProperty(value = "vodafoneCommFlat", required = false)
	private Double vodafoneCommFlat;
	
	@ApiModelProperty(value = "commisionType", required = false)
	private CommssionType commisionType;
	
}
