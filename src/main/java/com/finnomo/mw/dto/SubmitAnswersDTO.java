package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubmitAnswersDTO {

	@NotNull
	@NotEmpty
	@Schema(description = "This is answers field")
	private List<SubmitAnswerDTO> answers;

	@Schema(description = "This is approve reason field")
	private String approveReason;
	@Schema(description = "This is approve status field")
	private ApprovalStatus approveStatus;
	@Schema(description = "This is approve comment field")
	private String approveComment;
	@Schema(description = "This is mobile field")
	private String mobile;

}