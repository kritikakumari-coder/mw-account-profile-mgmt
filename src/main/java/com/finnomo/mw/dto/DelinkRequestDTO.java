package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;

import io.swagger.annotations.ApiModelProperty;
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
	private String residentId;
	@ApiModelProperty(value = "registered customer mobile {encrypted}", required = true, example = "")
	private String mobile;
	private Long agentLevelDataId;
	@ApiModelProperty(value = "approver reason", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	private String approveReason;

	@ApiModelProperty(value = "approval status", required = true)
	@NotNull
	private ApprovalStatus approveStatus;

	@ApiModelProperty(value = "approver comment", required = true)
	@NotEmpty
	@NotBlank
	@NotNull
	private String approveComment;

	@ApiModelProperty(value = "request type", required = true)
	@NotNull
	private BORequestType requestType;
	
	private Channel channel;
}
