package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@NoArgsConstructor
@ToString
@AllArgsConstructor
@Builder
public class ClaimAccountDTO {

	@Schema(description = "type of resident id, Send : QID For QatarId " + "and PASSPORT for Passport", required = true)
	private ResidentIdType ridType;

	@NotNull
	@NotBlank
	@NotEmpty
	@Schema(description = "resident id", required = true)
	private String rid;

	@NotNull
	@NotBlank
	@NotEmpty
	@Schema(description = "updated mobile number", required = true)
	private String updateMobileNo;
	@ApiModelProperty(value = "registered customer mobile {encrypted}", required = true, example = "")
	private String mobile;

	@Schema(description = "approver reason", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	private String approveReason;

	@Schema(description = "approval status", required = true)
	@NotNull
	private ApprovalStatus approveStatus;

	@Schema(description = "approver comment", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	private String approveComment;

	@Schema(description = "request type", required = true)
	@NotNull
	private BORequestType requestType;

	@Schema(description = "This is image ids field")
	private List<String> imageIds;

	@Schema(description = "This is user type field")
	private UserType userType;
	@Schema(description = "VF_ORGANIZATION, CICO_MERCHANT, CICO_ATM_MERCHANT, SMALL_SHOP_MERCHANT, UTILITY_MERCHANT, B2C_MERCHANT, SELF, LFR_MERCHANT,DIGITAL_PARTNER", required = true)
	private UserSubType userSubType;

}