package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SearchOrganisationDTO {

	//fetch 
	private String organisationCode;

	private String creatorMerchantCode;

	
	private String email;

	@NotNull(message = "message can't be null")
	private String mobile;

	private String crNo;

	private String nationality;

	private List<SearchOrganisationDataDTO> searchOrganisationDataDTOs;

	private String name;

	private Boolean isInitiatedDataReqd;

	// LIST_IPAY_CUSTOMERS
	private UserType userType;

	private List<UserSubType> userSubType;

	private String customerCode;

	private List<String> customerCodes;
}
