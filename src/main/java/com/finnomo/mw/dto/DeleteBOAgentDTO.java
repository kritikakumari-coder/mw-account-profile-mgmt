package com.finnomo.mw.dto;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DeleteBOAgentDTO {
	
	@ApiModelProperty(value = "agentIds", required = true)
	private List<String> agentIds;
	
}
