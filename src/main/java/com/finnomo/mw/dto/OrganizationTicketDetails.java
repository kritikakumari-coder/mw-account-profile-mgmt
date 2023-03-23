package com.finnomo.mw.dto;

import java.io.Serializable;

import lombok.Data;

@Data
public class OrganizationTicketDetails implements Serializable {

	private static final long serialVersionUID = 5984732988749326537L;

	private Long orgId;
	private String orgName;
	private String orgCode;
	private String orgEmail;
	private String orgType;
	private String orgSubType;
	private String orgNationality;
	private String orgContactNumber;
	private String orgExpiry;

}
