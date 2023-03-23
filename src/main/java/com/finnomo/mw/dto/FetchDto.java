package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.Data;

@Data
public class FetchDto implements Serializable {

	private static final long serialVersionUID = 3903240515889955739L;

	private String organizationCode;
	private String ticketNumber;
	private String nationality;
	private UserSubType userSubType;
	private UserType userType;
	private String mobile;

}
