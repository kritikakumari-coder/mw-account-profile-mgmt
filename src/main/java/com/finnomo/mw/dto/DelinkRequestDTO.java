package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class DelinkRequestDTO {

	@NotNull(message = "residentId can not be null")
	@Schema(description = "This is resident id field")
	private String residentId;
	@ApiModelProperty(value = "registered customer mobile {encrypted}", required = true, example = "")
	@Schema(description = "This is mobile field")
	private String mobile;
	@Schema(description = "This is agent Level Data Id field")
	private Long agentLevelDataId;
	@ApiModelProperty(value = "approver reason", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	@Schema(description = "This is approve reason field")
	private String approveReason;

	@ApiModelProperty(value = "approval status", required = true)
	@NotNull
	@Schema(description = "This is approve status field")
	private ApprovalStatus approveStatus;

	@ApiModelProperty(value = "approver comment", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	@Schema(description = "This is approve comment field")
	private String approveComment;

	@ApiModelProperty(value = "request type", required = true)
	@NotNull
	@Schema(description = "This is request type field")
	private BORequestType requestType;

	@Schema(description = "This is channel field")
	private Channel channel;
}
