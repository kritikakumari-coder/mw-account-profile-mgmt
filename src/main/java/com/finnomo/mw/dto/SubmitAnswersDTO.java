package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ApprovalStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubmitAnswersDTO {

	@NotNull
	@NotEmpty
	List<SubmitAnswerDTO> answers;

	private String approveReason;
	private ApprovalStatus approveStatus;
	private String approveComment;
	private String mobile;

}