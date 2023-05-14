package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import com.finnomo.mw.model.AgentCodeConfig.AgentType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class AgentCodeConfigDto {

	private Long agentId;
	private String agentCode;
	@NotNull
	private AgentType agentType;
	private String mobileNum;
	private String agentChannel;
	private String distributor;
}
