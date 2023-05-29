package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FetchAgentDTO {

	@ApiModelProperty(value = "request type, use request Type : UPDATE_KYC", required = true)
	@NotNull
	@Schema(description = "This is request type field", required = true)
	private BORequestType requestType;

	@ApiModelProperty(value = "record identifier", required = true)
	@NotNull
	@Schema(description = "This is record Id field")
	private Long recordId;

	@ApiModelProperty(value = " user mobile", required = true)
	@NotNull
	@NotEmpty
	@NotBlank
	@Schema(description = "This is mobile field")
	private String mobile;

	@ApiModelProperty(value = "CUSTOMER, STORE, ORGANIZATION, AGENT, SIGNATORY, BENEFICIARY, ORG_ADMIN", required = true)
	@Schema(description = "This is user type field")
	private UserType userType;
	@ApiModelProperty(value = "VF_ORGANISATION, CICO_MERCHANT, CICO_ATM_MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT, SELF, LFR_MERCHANT,DIGITAL_PARTNER", required = true)
	@Schema(description = "This is user sub type field")
	private UserSubType userSubType;
}
