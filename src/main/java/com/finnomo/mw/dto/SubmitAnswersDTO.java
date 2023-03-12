package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubmitAnswersDTO extends AgentInfoDTO {

	private static final long serialVersionUID = 1L;
	@NotNull
	@NotEmpty
	List<SubmitAnswerDTO> answers;

}