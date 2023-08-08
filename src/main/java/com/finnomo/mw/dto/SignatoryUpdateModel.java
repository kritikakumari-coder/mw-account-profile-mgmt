/**
 * 
 */
package com.finnomo.mw.dto;

import java.sql.Timestamp;
import java.util.List;

import javax.validation.constraints.Pattern;

import com.finnomo.mw.dto.SignatoryModel.SignatoryUserType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiv1.pandey
 *
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SignatoryUpdateModel {

	@Schema(description = "This is auth sign id field")
	private Long authSignId;
	@Pattern(regexp = "^[^0-9]+$", message = "value can contain only alphabets and special chars+space")
	@Schema(description = "This is name field")
	private String name;
	@Schema(description = "This is last name field")
	private String lastName;
	@Schema(description = "This is other name field")
	private String otherName;
	@Schema(description = "This is id details field")
	private IdDetail idDetails;
	@Schema(description = "This is nationality field")
	private String nationality;
	@Schema(description = "This is dob field")
	private Long dob;
	@Schema(description = "This is country of birth field")
	private String countryOfBirth;
	@Schema(description = "This is country of study field")
	private String countryOfStudy;
	@Schema(description = "This is country of residence field")
	private String countryOfResidence;
	@Schema(description = "This is residence field")
	private String residence;
	@Schema(description = "This is attachment field")
	@Pattern(regexp = "[YN]", message = "value either Y or N")
	private String attachment;
	@Schema(description = "This is current address field")
	private CustomerAddressDTO currentAddress;
	@Schema(description = "This is permanant address field")
	private CustomerAddressDTO permanentAddress;
	@Schema(description = "This is rfi required field")
	private Boolean isRfiRequired;
	

	private String rfiFields;

	private String signatoryId;
	
	private Timestamp createdTimestamp;
	private Timestamp updatedTimestamp;

	@Schema(description = "This is profession field")
	private String profession;
	@Schema(description = "This is signatory Image ids field")
	private List<String> signatoryImageIds;
	@Schema(description = "This is user type field")
	private SignatoryUserType userType;

}
