package com.finnomo.mw.dto;

import java.io.IOException;
import java.util.List;

import com.finnomo.mw.enums.CommissionType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.OrganizationDetails.SettlementOption;

import io.swagger.annotations.ApiModelProperty;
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
public class UpdateOrganisationDTO extends AgentInfoDTO {

	private static final long serialVersionUID = -6132816233347385029L;

	@ApiModelProperty(value = "organization code, to be used at store registration (encrypted)", required = true)
	private String organizationCode;

	@ApiModelProperty(value = "RFI date of est")
	private Long rfiDateOfEst;

	@ApiModelProperty(value = "RFI est remarks")
	private String rfiEstRemarks;

	@ApiModelProperty(value = "RFI overseas branch")
	private String rfiOverseasBranch;

	@ApiModelProperty(value = "RFI pa declaration")
	private String rfiPaDeclaration;

	@ApiModelProperty(value = "RFI place of est")
	private String rfiPlaceOfEst;

	@ApiModelProperty(value = "Address of est")
	private CustomerAddressDTO addressOfEst;

	@ApiModelProperty(value = "is RFI required")
	private Boolean isOrgRfiRequired;

	@ApiModelProperty(value = "Organisation email")
	private String orgEmail;

	@ApiModelProperty(value = "Organisation mobile")
	private String orgMobile;

	@ApiModelProperty(value = "VAT registration number")
	private String vatRegNo;

	@ApiModelProperty(value = "VAT status")
	private String vatStatus;

	@ApiModelProperty(value = "Agent code")
	private String agentCode;

	@ApiModelProperty(value = "Settlement option (MONTHLY, WEEKLY, DAILY, MANUAL)")
	private SettlementOption settlementOption;

	@ApiModelProperty(value = "Longitude")
	private String longitude;

	@ApiModelProperty(value = "Latitude")
	private String latitude;

	@ApiModelProperty(value = "Signatory list")
	private List<SignatoryUpdateDTO> signatory;
	
	@ApiModelProperty(value = "Power of Attorney")
	private SignatoryUpdateDTO powerOfAttorney;

	@ApiModelProperty(value = "Agent data")
	private AgentUpdateDTO agentUpdateDTO;

	@ApiModelProperty(value = "Organisation userType")
	private UserType orgUserType;

	@ApiModelProperty(value = "Organisation userSubType")
	private UserSubType orgUserSubType;
	
	@ApiModelProperty(value = "Computer card Expiry")
	private Long ccExpiry;
	
	@ApiModelProperty(value = "Address of Hq")
	private CustomerAddressDTO addressOfHq;

	@ApiModelProperty(value = "Notification E-Mail")
	private String notificationEmail;
	
	@ApiModelProperty(value = "Organisation landline number")
	private String landline;
	
	@ApiModelProperty(value = "Commission Type values to updated i.e: MERCHANT1, MERCHANT2...MERCHANT7")
	private CommissionType commissionType;
	
	@ApiModelProperty(value = "Organisation sector")
	private String orgSector;
	
	@ApiModelProperty(value = "Service offering")
	private String serviceOffering;
	
	@ApiModelProperty(value = "Average expected transactions")
	private String averageExpectedTransactions;
	
	@ApiModelProperty(value = "CR Expiry date", required = true)
	private Long crExpiry;
	
	@ApiModelProperty(value = "Number of Branches")
	private String numberOfBranches;
	
	@ApiModelProperty(value = "Merchant Commision update details")
	private List<OrganisationServiceChargeDTO> organisationServiceChargeDTO;
	
	@ApiModelProperty(value = "Business category, to be choose by user", required = false)
	private String businessCategory;
	
	@ApiModelProperty(value = "CR Number for Org", required = false)
	private String commercialRegistrationNumber;
	
	@ApiModelProperty(value = "ccEst Number for Org", required = false)
	private String ccEstablishmentNumber;
	
	@ApiModelProperty(value = "trade name details", required = false)
	private String tradeName;
	
	@ApiModelProperty(value = "new signatory data in case of new CC", required = false)
	private List<SignatoryUpdateDTO> newSignatory;
	
	@ApiModelProperty(value = "Organisation name", required = false)
    private String orgName;
	
	@ApiModelProperty(value = "Merchant Url", required = false)
    private String merchantUrl;

	@ApiModelProperty(value = "Digital Capabilities", required = false)
    private Boolean digitalCapabilities;

	private Boolean fundTransferBoCapabilities;
	private Boolean fundTransferApiCapabilities;
	
	private void writeObject(java.io.ObjectOutputStream stream)
	        throws IOException {
	    stream.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream stream)
	        throws IOException, ClassNotFoundException {
	    stream.defaultReadObject();
	}
}
