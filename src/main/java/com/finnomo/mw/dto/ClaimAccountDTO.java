package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ResidentIdType;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@NoArgsConstructor
@ToString
public class ClaimAccountDTO extends AgentInfoDTO {

	private static final long serialVersionUID = 1L;

//	@ApiModelProperty(value = "type of resident id, Send : QID For QatarId "
//	+"and PASSPORT for Passport",required=true)
	private ResidentIdType ridType;

	@NotNull
	@NotBlank
	@NotEmpty
//	@ApiModelProperty(value = "resident id", required = true)
	private String rid;

	@NotNull
	@NotBlank
	@NotEmpty
//	@ApiModelProperty(value = "updated mobile number", required = true)
	private String updateMobileNo;

}