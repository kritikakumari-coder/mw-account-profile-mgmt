package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.model.UserDetail;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MerchantUpgradeDto {

//	from frontend request
	@Schema(description = "This is organization code field")
	private Long customerId;

	@ApiModelProperty(value = "addressOfHQ")
	@NotNull
	@Schema(description = "This is address of Hq field", required = true)
	private Address addressOfHQ;

	@JsonIgnore
	private Boolean isAutoApproved;
	@JsonIgnore
	private BORequestType requestType;

	@JsonIgnore
	private CustomerProfile customerProfile;
	@JsonIgnore
	private OrganizationDetails organizationDetails;
	@JsonIgnore
	private UserDetail userDetail;

}
