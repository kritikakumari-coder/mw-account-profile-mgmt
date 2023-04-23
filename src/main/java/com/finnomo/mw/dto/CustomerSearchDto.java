package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class CustomerSearchDto extends SearchDto {

	private static final long serialVersionUID = -5147087405293215852L;

	@NotBlank
	@NotEmpty
	@NotNull
	private String nationality;

	private Boolean isInitiatedDataReqd;

	private List<Long> customerIds;

}
