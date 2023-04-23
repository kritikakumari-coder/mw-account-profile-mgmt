package com.finnomo.mw.dto;

import java.io.Serializable;
import java.util.List;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerRFIFields;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;
import lombok.Data;

@Data
public class AgentUpdateDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -1981673147294173767L;

	private String otherName;

	private Boolean isRfiRequired;

	@ApiModelProperty(value = "country of study", required = false)
	private String countryOfStudy;

	@ApiModelProperty(value = "country of residence", required = false)
	private String countryOfResidence;

	@ApiModelProperty(value = "country of birth", required = false)
	private String countryOfBirth;

	@ApiModelProperty(value = "profession", required = false)
	private String profession;

	@ApiModelProperty(value = "zone number", required = false)
	private String zoneNumber;

	@ApiModelProperty(value = "street number", required = false)
	private String streetNumber;

	@ApiModelProperty(value = "building number", required = false)
	private String buildingNumber;

	@ApiModelProperty(value = "unit number", required = false)
	private String unitNumber;
	
	@ApiModelProperty(value = "Source of fund")
	private String sourceOfFund;
	
	@ApiModelProperty(value = "Agent Email", required = false)
	private String userEmail;

	private String userMobile;

	@Pattern(regexp="^[^0-9]+$", message="value can contain only alphabets and special chars+space") 
	private String name;
	
	@ApiParam(value = "Resident ID", required = true)
	private String residentId;
	
	private String nationality;
	
	private Long dob;
	@NotNull(message = "Agent RID Expiry is mandatory")
	private Long ridExpiry;
	
	private UserType customerType;
	
	private UserSubType customerSubType;

	@ApiParam(value = "QID, PASSPORT ,QatarID , PP, CRID", required = true)
	private ResidentIdType residentIdType;
		
	private String agentCode;
	
	@ApiModelProperty(value = "ID issue date")
	private Long issueDate;

	@ApiModelProperty(value = "ID issue country")
	private String issueCountry;

	private String agentMessage;

	private String rfiFields;
	
	@ApiModelProperty(value = "agent other mobile number")
	private String agentOtherMobile;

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
