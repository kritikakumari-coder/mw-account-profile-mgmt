package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModelProperty;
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
@ToString
@Builder
public class CustomerAgentCodeDTO {

	private Long agentId;

	@ApiModelProperty(value = "agentCode", required = true)
	@NotNull(message = "agentCode cannot be null")
	@NotEmpty(message = "agentCode cannot be empty")
	@NotBlank(message = "agentCode cannot be blank")
	private String agentCode;

	private String salesChannel;

	private String distributor;

}
