package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubmitAnswerDTO {

//	@ApiModelProperty(value = "question id ", required = true)
	@NotNull
	private Long questionId;
//	@ApiModelProperty(value = "answer", required = true)
	@NotNull
	@NotBlank
	@NotEmpty
	private String answer;

}