package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubmitAnswerDTO {

//	@ApiModelProperty(value = "question id ", required = true)
	@NotNull
	@Schema(description = "This is question id field")
	private Long questionId;
//	@ApiModelProperty(value = "answer", required = true)
	@NotNull
	@NotBlank
	@NotEmpty
	@Schema(description = "This is answer field")
	private String answer;

}