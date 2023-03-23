package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProfile implements Serializable {

	private static final long serialVersionUID = -6799391340018357841L;

	public enum CustomerType {
		VODAFONE, NON_VODAFONE;
	}

	public enum OrganisationWalletType {
		BUSINESS, CUSTOMER;
	}

	public enum AmlResponseStatus {
		INPROCESS, REJECT, HOLD, CLEAN, PENDING, TIMEOUT, AML_EXCEPTION, FAILED, DATA_NOT_FOUND, PERIODIC_REJECT
	}

	private Double faceMatchScore;

	private Double livelinessScore;

	private Double ocrValue;
	private Boolean isAutoApproved;
	private Long customerProfileId;
	private Long customerId;
	private Long parentCustomerId;
	private String residentId;
	private ResidentIdType residentIdType;
	private String email;
	private String mobile;
	private String gender;
	private String firstName;
	private String middelName;
	private String lastName;
	private Date dateOfBirth;
	private String customerLanguage;
	private String customerNationality;
	private String customerTrustedDeviceid;
	private String customerTrustedDeviceType;
	private UserType userType;
	private String taxAccountNumber;
	private Boolean isEnabled;
	private String kinName;
	private String kinId;
	private String kinIdType;
	private String kinNationality;
	private String kinRelation;
	private String serviceNumber;
	private OrganisationWalletType orgWalletType;
	private AmlResponseStatus amlResponseStatus;
	private AmlDisplayStatus amlDisplayStatus;
	private Timestamp amlCheckDateTime;
	private Boolean isAmlresubmitReqd;
	private String referenceId;
	private Boolean isEmailVerified;
	private Timestamp emailVerificationDate;
	private String customerHomePhone;

	private Boolean isNotificationEnabled;
	private String fatherName;
	private String passPortNum;
	private String countryOfBirth;
	private String placeOfBirth;
	private String sourceOfFunds;
	private String sourceOfFundCode;
	private Date passPortExpiryDate;
	private CustomerType customerType;
	private Integer passcodeChangeCounter;
	private Integer deviceChangeCounter;
	private Integer forgotPasscodeCounter;
	private String qcbAccountRegistrationId;
	private Integer invalidLoginCounter;
	private Integer onlineVerificationCounter;
	private Integer kycUpdateCounter;
	private String appLanguage;
	private String qatarVisaNumber;
	private String longitude;
	private String latitude;
	private String ipAddress;
	private String qcbStatus;
	private Timestamp qcbCheckDateTime;
	private boolean isActive;
	private String mobileNumber;
	private String customerDeviceId;
	private String creatorMerchantCode;
	private String commercialRegistrationNumber;
	private Boolean isDeleted;
	private UserSubType userSubType;
	private String agentCode;

	public String getFullName() {
		return this.firstName + (!StringUtils.isBlank(this.middelName) ? " " + this.middelName : "")
				+ (!StringUtils.isBlank(this.lastName) ? " " + this.lastName : "");
	}

	@JsonIgnore
	private Timestamp createdTimestamp;
	@JsonIgnore
	private Timestamp updateTimestamp;
}
