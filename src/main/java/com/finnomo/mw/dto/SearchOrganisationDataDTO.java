package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.MerchantType;
import com.finnomo.mw.enums.UserSubType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchOrganisationDataDTO implements Serializable{

	private static final long serialVersionUID = 952591985825725170L;

	private String name;

	private Long organisationCode;

	private MerchantType merchantType;

	private UserSubType userSubType;

	private String creatorMerchantCode;

	//LIST_IPAY_CUSTOMERS
	private Long customerCode;
	
	private String email;

	private String mobile;

	private String crNo;
}
