package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class DelinkRequestDTO extends AgentInfoDTO{
	
	private static final long serialVersionUID = 1L;
	@NotNull(message = "residentId can not be null")
	private String residentId;

}
