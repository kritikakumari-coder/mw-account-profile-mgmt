package com.finnomo.mw.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class DeleteBOAgentDTO {

	@Schema(description = "agentIds", required = true)
	private List<String> agentIds;

}
