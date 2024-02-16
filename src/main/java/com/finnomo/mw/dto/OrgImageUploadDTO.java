package com.finnomo.mw.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrgImageUploadDTO {
	
	@NotEmpty
	@NotNull(message = "organizationCode is mandatory")
	private String organizationCode;
	
//	private String signatoryId;
	
	private String ticketId;
}
