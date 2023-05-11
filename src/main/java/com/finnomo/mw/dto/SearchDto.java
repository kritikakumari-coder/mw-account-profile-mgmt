package com.finnomo.mw.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.Data;

@Data
public class SearchDto implements Serializable {

	private static final long serialVersionUID = 3903240515889955739L;

//	request from frontend
	private String mobile;
	private String email;
	private List<Long> customerIds;
	private List<UserSubType> userSubTypes;
	private ResidentIdType idType;
	private String idNumber;
	private String name;
	
	private Long startDate;
	private Long endDate;
	private String ticketIdOrMobileOrName;
	private String ticketType;


	private Integer currentPageNo;
	private Integer pageSize;
//	my own benefit
	private UserType userType;
	
	private String journeyCode;
	
	
	public void addCustomerId(Long id) {
		if(this.customerIds == null)
			this.customerIds = new ArrayList<>();
		this.customerIds.add(id);
	}

}
