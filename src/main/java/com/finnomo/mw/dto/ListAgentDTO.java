package com.finnomo.mw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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

	@Schema(description = "This is organization code field")
	private String orgCode;
	@Schema(description = "This is email id field")
	private String emailId;
	@Schema(description = "This is mobile field")
	private String mobile;
	@Schema(description = "This is start date field")
	private Long startDate;
	@Schema(description = "This is end date field")
	private Long endDate;
	@Schema(description = "This is org type field")
	private String orgType;
}
