package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sandeep4.chauhan
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserKycListData implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private Boolean isEnabled;
	private Long customerId;
	private KycType kycType;
	private KycStatus kycStatus;
	private String mobile;
	private String kycTicketId;
	private String kycTicketType;
	private Long creationDateTime;
	private String residentId;
	private Long kycExpiryDate;
	private Long kycDetailsId;
	private UserType userType;
	private String nationality;
	private String userName;
	private UserSubType userSubType;
	

	public UserKycListData(CustomerKyc kyc, CustomerProfile customerProfile) {
		super();
		this.isEnabled = kyc.getIsEnabled();
		this.customerId = kyc.getCustomerId();
		this.kycType = kyc.getKycType();
		this.kycStatus = kyc.getKycStatus();
		this.kycTicketId = kyc.getKycTicketId();
		this.kycTicketType = kyc.getTicketType();
		this.creationDateTime = kyc.getCreationDateTime() == null ? null : kyc.getCreationDateTime().getTime();
		this.kycExpiryDate = kyc.getRidExpiryDate() == null ? null : kyc.getRidExpiryDate().getTime();
		this.residentId = kyc.getResidentId();
		this.kycDetailsId = kyc.getKycDetailsId();
		this.mobile = customerProfile.getMobile();
		this.userType = customerProfile.getUserType();
		this.nationality = customerProfile.getCustomerNationality();
		this.userName = customerProfile.getFullName();
		this.userSubType = customerProfile.getUserSubType();
	}
	
}
