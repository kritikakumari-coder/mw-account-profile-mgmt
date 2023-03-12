package com.finnomo.mw.dto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.BOUserType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AgentInfoDTO implements Serializable {
	private static final long serialVersionUID = 1L;

//	@ApiModelProperty(value = "registered customer mobile {encrypted}", required = true, example = "")
	private String mobile;

	private Long agentLevelDataId;

//	@ApiModelProperty(value = "agent id", required = true)
//	@NotEmpty
//	@NotBlank
//	@NotNull
	private String agentId;

//	@ApiModelProperty(value = "approver reason", required = true)
//	@NotEmpty
//	@NotBlank
//	@NotNull
	private String approveReason;

//	@ApiModelProperty(value = "approval status", required = true)
//	@NotNull
	private ApprovalStatus approveStatus;

//	@ApiModelProperty(value = "approver comment", required = true)
//	@NotEmpty
//	@NotBlank
//	@NotNull
	private String aprroveComment;

//	@ApiModelProperty(value = "agent name", required = false)
	private String agentName;

//	@ApiModelProperty(value = "request type", required = true)
//	@NotNull
	private BORequestType requestType;

//	@ApiModelProperty(value = "user type", required = true)
//	@NotNull
	private BOUserType userType;

//	@ApiModelProperty(value = "is checker reqd",  required = true)
//	@NotNull
	private Boolean ischeckerReqd;

//	@ApiModelProperty(value = "ticket category", required = false)
	private String ticketCategory;

//	@ApiModelProperty(value = "reference id", required = false)
	private String referenceId;

//	@ApiModelProperty(value ="CUSTOMER, STORE, ORGANIZATION, AGENT, SIGNATORY, BENEFICIARY, ORG_ADMIN", required = true)
	private UserType userTypeCheck;
//	@ApiModelProperty(value = "VF_ORGANISATION, CICO_MERCHANT, CICO_ATM_MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT, SELF, LFR_MERCHANT,DIGITAL_PARTNER", required = true)
	private UserSubType userSubType;
}
