package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FetchDto implements Serializable {

	private static final long serialVersionUID = 3903240515889955739L;

	private String organizationId;
	private String ticketNumber;
	private String nationality;
	private UserSubType userSubType;
	private UserType userType;
	private String mobile;
	private String agentType;
	private String emailId;
	private String journeyCode;
	private String storeMobileNo;
	private String storeUniqueId;

}
