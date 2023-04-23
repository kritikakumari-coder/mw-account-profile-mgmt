package com.finnomo.mw.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTicketDTO implements Serializable {

	private static final long serialVersionUID = -1072523609246557291L;
	private String name;
	private String contactNumber;
	private String emailId;
	private String department;
	private String jobTitle;
	private String address;
	private Long customerId;
}