package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.SubKYCTypes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class SubKycDTO {
	@JsonProperty(value = "id")
	private Long id;
	@JsonProperty(value = "subKycType")
	private SubKYCTypes subKycType;
	@JsonProperty(value = "subKycStatus")
	private KycStatus subKycStatus;
	@JsonProperty(value = "customerId")
	private String customerId;
	@JsonProperty(value = "customerKycId")
	private Long customerKycId;
	@JsonProperty(value = "isActive")
	private Boolean isActive;
}
