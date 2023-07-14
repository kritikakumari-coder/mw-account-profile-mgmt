package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.UserSubType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */
@Getter
@Setter
@NoArgsConstructor
public class StoreUpdateDto {

	@Schema(description = "This is mobile field")
	private String mobile;
	
	@Schema(description = "This is email field")
	private String email;
	
	@Schema(description = "This is residentId field")
	private String residentId;
	
	@Schema(description = "This is first name field")
	private String firstName;
	
	@Schema(description = "This is last name field")
	private String lastName;
	
	@Schema(description = "This is middle name field")
	private String middleName;
	
	@Schema(description = "This is organization code field")
	private String organizationCode;
	
	@Schema(description = "This is nationality field")
	private String nationality;
	
	@Schema(description = "This is store level field")
	private String storeLevel;
	
	@Schema(description = "This is user sub type field")
	private UserSubType userSubType;
	
	@Schema(description = "This is longitude field")
	private String longitude;
	
	@Schema(description = "This is latitude field")
	private String latitude;

	@Schema(description = "This is commercialRegistrationNumber field")
	private String commercialRegistrationNumber;

	@Schema(description = "This is merchantIdentifierParameter field")
	private String merchantIdentifierParameter;

	@Schema(description = "This is balance alret enable/diable field")
	private Boolean isStoreBalaceAlertEnabled;

	@Schema(description = "This is cutoffBalance field")
	private Double cutoffBalance;

	@Schema(description = "This is location field")
	private String location;
	
	@Schema(description = "This is address field")
	private CustomerAddressDTO address;

	@NotNull
	@Schema(description = "This is store id field", required = true)
	private Long storeId;
	
	@Schema(description = "This is created agent id field")
	private String createdAgentId;

}
