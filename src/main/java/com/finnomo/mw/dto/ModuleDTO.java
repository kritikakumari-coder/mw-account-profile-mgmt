package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@ToString
@Builder
public class ModuleDTO {

	@NotNull
	@NotBlank
	@Schema(description = "This is uri field", required = true)
	private String uri;

	@Schema(description = "This is mobileEmail of a customer")
	private String mobileEmail;

}
