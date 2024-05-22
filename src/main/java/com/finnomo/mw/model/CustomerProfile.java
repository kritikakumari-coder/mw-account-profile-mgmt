package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

import org.apache.commons.lang3.StringUtils;

import com.finnomo.mw.enums.AccountType;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CustomerProfile implements Serializable {

	private static final long serialVersionUID = -6799391340018357841L;

	public enum CustomerType {
		VODAFONE, NON_VODAFONE;
	}

	public enum OrganizationWalletType {
		BUSINESS, CUSTOMER;
	}

	public enum MerchantType {
		LFR, DIGITAL_PARTNER
	}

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
	private OrganizationWalletType orgWalletType;
	private String taxAccountNumber;
	private Boolean isEnabled;
	private ThirdPartyStatus amlResponseStatus;
	private AmlDisplayStatus amlDisplayStatus;
	private Timestamp amlCheckDateTime;
	private Boolean isAmlresubmitReqd;
	private String referenceId;
	private Boolean isEmailVerified;
	private Timestamp emailVerificationDate;
	private String customerHomePhone;
	private Timestamp updateTimestamp;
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
	private Date qatarVisaExpiryDate;
	private String serviceNumber;
	private String longitude;
	private String latitude;
	private String ipAddress;
	private String qcbStatus;
	private Timestamp qcbCheckDateTime;
	private Boolean isActive;
	private String mobileNumber;
	private String customerDeviceId;
	private Timestamp createdTimestamp;
	private String creatorMerchantCode;
	private String commercialRegistrationNumber;
	private Boolean isDeleted;
	private UserSubType userSubType;
	private String agentCode;
	private Boolean isPep;
	private Double faceMatchScore;
	private Double livelinessScore;
	private Double ocrValue;
	private Boolean isAutoApproved;
	private String countryOfStudy;
	private String profession;
	private MerchantType merchantType;
	private AccountType accountType;
	private String createdBy;
	private String sponsor;
	private String countryOfResidence;
	private String expectedIncome;
	private String additionalName;
	private Boolean isTxnEmailNotificationEnabled;
	private String storeType;
	private Boolean isDelinked;
	private Boolean isBiometricPopUp;
	private String virtualIban;
	private String virtualActNumber;
	private Boolean isWpsEnabled;
	private Double qidScore;
//	private String leavingReason;
//	private Timestamp deregisterTimestamp;

	public String getFullName() {
		return this.firstName + (!StringUtils.isBlank(this.middelName) ? " " + this.middelName : "")
				+ (!StringUtils.isBlank(this.lastName) ? " " + this.lastName : "");
	}

}
