package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ResidentIdType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class VerifyQIDAndMobileDTO {

//	@ApiModelProperty(value = "type of resident id, Send : QID For QatarId "
//			+ "and PASSPORT for Passport", required = true)
	private ResidentIdType ridType;

//	@ApiModelProperty(value = "resident id", required = true)
	private String rid;

//	@ApiModelProperty(value = "mobile (encrypted)", required = true)
	private String mobile;
}
