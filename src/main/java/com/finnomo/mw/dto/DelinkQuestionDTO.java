package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DelinkQuestionDTO {

	private Long id;

	private String question;

	private String description;

	private String answer;

	private String inputType;

	private Boolean inputConstraintRequired;

	private String inputConstraint;

}
