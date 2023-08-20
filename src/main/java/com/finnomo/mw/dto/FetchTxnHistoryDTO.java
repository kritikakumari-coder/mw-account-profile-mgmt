package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionStatus;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.enums.VendorCodeEnum;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class FetchTxnHistoryDTO {

	@ApiModelProperty(value = "Transaction id, to be used only for back office, to be used along with nationality", required = false)
	private String txnId;
	@ApiModelProperty(value = "For which customer use want to fetch the transaction history. ", required = false)
	private String mobile;
	@ApiModelProperty(value = "Limit If you required filtered data ", required = false)
	private Integer limit;
	@ApiModelProperty(value = "start date from where filter is apply ", required = false)
	private Long startDate;
	@ApiModelProperty(value = "end date whete filer is end ", required = false)
	private Long endDate;
	@ApiModelProperty(value = "If you want to filter transaction based on Type ", required = false)
	String txnType;
	
	@ApiModelProperty(value = "If you want to filter transaction based on multiple Transaction Types", required = false)
	private List<TransactionType> txnTypes;
	
	@ApiModelProperty(value = "If you want transactions for passbook", required = false)
	private boolean passbook;
	
	@ApiModelProperty(value = "nationality, send ALL for All Access Agent and specific nationality for specific access, "
			+ "To be used only for WEB, Mandatory for WEB Channel", required = false, example = "ALL")
	private String nationality;

	private TransactionStatus txnStatus;
	private TransactionAction action;
	
	private Long organizationCode;
	

	@ApiModelProperty(value = "vendor, To be used only for WEB", required = false, example = "GE")
	private VendorCodeEnum vendor;
	
	@ApiModelProperty(value ="CUSTOMER, STORE, ORGANIZATION, AGENT, SIGNATORY, BENEFICIARY, ORG_ADMIN", required = true)
	private UserType userType;
	@ApiModelProperty(value = "VF_ORGANISATION, CICO_MERCHANT, CICO_ATM_MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT, SELF, LFR_MERCHANT,DIGITAL_PARTNER", required = true)
	private UserSubType userSubType;
}