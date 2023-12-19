package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.TerminalCategory;
import com.finnomo.mw.model.TerminalDetails.POSModel;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TerminalUpdateRequestDTO {

	
	@ApiModelProperty(value = "terminal ID", required = false)
	private Long terminalId;	

	@ApiModelProperty(value = "terminal status", required = false)
	private Status status;

	@ApiModelProperty(value = "terminal name", required = false)
	private String terminalName;

	@ApiModelProperty(value = "SSM latitude", required = false)
	private String ssmLatitude;

	@ApiModelProperty(value = "SSM longitude", required = false)
	private String ssmLongitude;

	@ApiModelProperty(value = "SSM address", required = false)
	private String ssmAddress;

	@ApiModelProperty(value = "SSM coordinates", required = false)
	private String ssmCoordinates;

	@ApiModelProperty(value = "created username for POS signup")
	private String userName;
	
	@ApiModelProperty(value = "created password for POS signup")
	private String encPassword;

	@ApiModelProperty(value = "Terminal Category")
	private TerminalCategory terminalCategory;
	
	private Boolean isLoginEnable;
	
	@ApiModelProperty(value = "Transaction via POS refund flag")
	private Boolean enableRefund;
	
	@ApiModelProperty(value = "Terminal Model type")
	private POSModel posModel;
	
	@ApiModelProperty(value = "Terminal sim number")
	private String simNumber;
	
	@ApiModelProperty(value = "Terminal device id")
	private String posDeviceId;
	
	@ApiModelProperty(value = "Terminal agent mobile")
	private String msisdn;
	
	@ApiModelProperty(value = "Utilities payment POS")
	private Boolean customerPaymentPOS;

	@ApiModelProperty(value =  "cashInPOS")
	private Boolean cashInPOS;

}
