package com.finnomo.mw.dto;

import java.util.List;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerRFIFields;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class AgentDetailsDTO {

	@NotNull(message = "Agent's userEmail is mandatory")
	private String userEmail;

	@NotNull(message = "Agent's userMobile is mandatory")
	private String userMobile;

	@NotNull(message = "Agent's name is mandatory")
	@Pattern(regexp = "^\\D+$", message = "value can contain only alphabets and special chars+space")
	private String name;

//	@ApiParam(value = "Resident ID", required = true)
	private String residentId;

	private String nationality;

//	@NotNull(message = "Agent Date of birth is mandatory")
	private Long dob;
//	@NotNull(message = "Agent RID Expiry is mandatory")
	private Long ridExpiry;

	private UserType customerType;

	private UserSubType customerSubType;

//	@ApiParam(value = "QID, PASSPORT ,QatarID , PP, CRID", required = true)
	private ResidentIdType residentIdType;

	private Boolean isRfiRequired;

	private String agentCode;

//	@ApiModelProperty(value = "ID issue date")
	private Long issueDate;

//	@ApiModelProperty(value = "ID issue country")
	private String issueCountry;

//	@ApiModelProperty(value = "RFI additional names")
	private String rfiAdditionalNames;

//	@ApiModelProperty(value = "RFI attachement")
	private String rfiAttachment;

//	@ApiModelProperty(value = "RFI address zone number")
	private String rfiAddrZoneNumber;

//	@ApiModelProperty(value = "RFI address street number")
	private String rfiAddrStreetNumber;

//	@ApiModelProperty(value = "RFI building number")
	private String rfiBuildingNumber;

//	@ApiModelProperty(value = "RFI unit number")
	private String rfiUnitNumber;

//	@ApiModelProperty(value = "RFI address country")
	private String rfiAddrCountry;

//	@ApiModelProperty(value = "RFI country of study")
	private String rfiCountryOfStudy;

//	@ApiModelProperty(value = "RFI profession")
	private String rfiProfession;

//	@ApiModelProperty(value = "RFI  source of fund")
	private String rfiSourceOfFund;

//	@ApiModelProperty(value = "RFI place of birth")
	private String rfiPlaceOfBirth;

	private String agentMessage;

	private String rfiFields;

	// New fields for merchant enhancement as they are required at BO end
	private String agentLevel;
	private String agentType;
	private Boolean createTechUser;
	private String createdBy;
	private String emailId;
	private String fullName;
	private String msisdn;
	private Long organisationId;
	private String organisationType;
	private String siebelUsername;
	private Long storeId;
	private String storeMobile;
	private String storeType;
	private String storeSubType;

	private String agentOtherMobile;
	// CR261
	private String lastLongitude;
	private String lastLatitude;

	public void setRfiFields(List<CustomerRFIFields> rfiList) {
		StringBuilder strBuilder = new StringBuilder();
		if (!CollectionUtils.isEmpty(rfiList)) {
			for (CustomerRFIFields rfiField : rfiList) {
				strBuilder.append(rfiField.getRfiFieldName()).append(ApplicationConstants.Delimiters.COMMA);
			}
			this.rfiFields = strBuilder.substring(0, strBuilder.length() - 1);
		} else {
			this.rfiFields = ApplicationConstants.Delimiters.BLANK;
		}
	}
}
