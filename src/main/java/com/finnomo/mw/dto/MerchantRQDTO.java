package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class MerchantRQDTO {
	
	private Boolean isFavourite;
	
	@NotNull
	@NotEmpty
	@NotBlank
	private String amount;
	
	private String comment;
}
