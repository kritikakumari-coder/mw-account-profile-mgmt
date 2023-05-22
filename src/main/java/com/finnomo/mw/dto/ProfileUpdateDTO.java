package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.AccountType;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProfileUpdateDTO {

	private Long customerId;
	private String appLanguage;
	private Boolean isNotificationEnabled;
	
	@ApiModelProperty(value = "source of funds", required = false)
	private String sourceOfFunds;
	
	private Boolean isTxnEmailNotificationEnabled;
	
	@ApiModelProperty(value = "Account Type")
	private AccountType accountType;
		
	@ApiModelProperty(value = "country of birth", required = false)
	private String countryOfBirth;
	
	@ApiModelProperty(value = "father's name", required = false)
	private String fatherName;

	@ApiModelProperty(value = "place of birth", required = false)
	private String placeOfBirth;
	
	@ApiModelProperty(value = "profession", required = false)
	private String profession;
	
	@ApiModelProperty(value = "Sponsor")
	private String sponsor;
	
	@ApiModelProperty(value = "expectedIncome")
	private String expectedIncome;
	
	@ApiModelProperty(value = "country of study", required = false)
	private String countryOfStudy;
	

	@ApiModelProperty(value = "countryOfResidence")
	private String countryOfResidence;
	
	@ApiModelProperty(value = "agent code", required = false)
	private String agentCode;
	

	@ApiModelProperty(value = "customer address", required = false)
	private List<CustomerAddressDTO> customerAddress;
	
	@ApiModelProperty(value = "additionalName", required = false)
	private String additionalName;
	
	@ApiModelProperty(value = "isRfiUpdate", required = false)
	private Boolean isRfiUpdate;
	
	//consumed via diff api
	private String mobile;
	
		

	
}
