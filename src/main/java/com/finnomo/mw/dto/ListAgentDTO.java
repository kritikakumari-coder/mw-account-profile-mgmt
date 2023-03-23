package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class ListAgentDTO {

	@NotBlank
	private String orgCode;

	private String emailId;

	private String mobile;

	private Long startDate;

	private Long endDate;

	private String orgType;
}
