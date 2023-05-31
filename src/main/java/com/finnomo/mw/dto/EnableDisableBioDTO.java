package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@ApiModel
public class EnableDisableBioDTO {

	@ApiModelProperty(value = "User Boi Action", required = true, example = "E", allowableValues = "E/D")
	@NotNull(message = "Bio Action Cannot null")
	@NotEmpty(message = "Bio Action Cannot null")
	@NotBlank(message = "Bio Action Cannot null")
	@Schema(description = "This is action field", required = true, allowableValues = { "E", "D" }, example = "E")
	private String action;

}
