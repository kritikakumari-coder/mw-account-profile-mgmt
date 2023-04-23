package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.UserDetail.UserDetailType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailDTO {

//	@ApiModelProperty(value = "customerId", required = true)
//	private Long customerId;

	@JsonProperty(value = "email", required = true)
	private String email;

	@JsonProperty(value = "referenceId", required = true)
	private String referenceId;

	@JsonProperty(value = "mobile", required = true)
	private String mobile;

	@JsonProperty(value = "username")
	private String username;

	@JsonProperty(value = "userType")
	private UserType userType; // org,customer/store

	@JsonProperty(value = "loginType")
	private UserDetailType loginType; // agent

	@JsonProperty(value = "userSubType")
	private UserSubType userSubType; // org - merchant types, customer -self, store- pending

}
