package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.SubKYCTypes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class SubKyc implements Serializable {

	private static final long serialVersionUID = -7222127358956696808L;

	private Long id;
	private SubKYCTypes subKycType;
	private Boolean isActive;
	private KycStatus subKycStatus;
	private String customerId;
	private Long customerKycId;
	Timestamp creationDateTime;
	Timestamp updateTimestamp;

}
