package com.finnomo.mw.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SearchDto implements Serializable {

	private static final long serialVersionUID = 3903240515889955739L;

//	request from frontend
	@ApiModelProperty(value = "Creator Merchant code")
	@Schema(description = "This is creater merchant code field")
	private String creatorMerchantCode;
	
	@Schema(description = "This is customer/org mobile field")
	private String mobile;
	@Schema(description = "This is customer/org email field")
	private String email;
	@Schema(description = "This is List of customerIds/ organization codes field")
	private List<Long> customerIds;
	@Schema(description = "This is List of user sub Types field")
	private List<UserSubType> userSubTypes;
	@Schema(description = "This is idType field")
	private ResidentIdType idType;
	@Schema(description = "This is idNumber field")
	private String idNumber;
	@Schema(description = "This is customer/org name field")
	private String name;

	@Schema(description = "This is start Date field")
	private Long startDate;
	@Schema(description = "This is end date field")
	private Long endDate;
	@Schema(description = "This is ticket id or mobile or name field")
	private String ticketIdOrMobileOrName;
	@Schema(description = "This is ticket Type field")
	private String ticketType;
	@Schema(description = "This is kyc status field")
	private KycStatus kycStatus;
	
//	my own benefit
	@JsonIgnore
	private UserType userType;

	@Schema(description = "This is journey code field before signup")
	private String journeyCode;
	
	@Schema(description = "This is crNumber field before signup")
	private String crNo;

	private List<UserSubType> excludeUserSubType; //for m2m change

	public void addCustomerId(Long id) {
		if (this.customerIds == null)
			this.customerIds = new ArrayList<>();
		this.customerIds.add(id);
	}
	
	public List<Long> getCustomerIds() {
		if (this.customerIds == null)
			this.customerIds = new ArrayList<>();
		return this.customerIds;
	}

}
