package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerVendorProfile implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -56417980914550269L;
	
	public enum VendorType {
		MYBOOK;
	}
	
	@JsonIgnore
	private Long id;
	
	@JsonIgnore
	private Long customerId; 
	
	private VendorType vendorType;
	private String membershipId;
	private String uniqueUserId; 
	private Timestamp updateMembershipIdTimestamp;

}
