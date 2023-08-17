package com.finnomo.mw.dto;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.finnomo.mw.model.CustomerRFIFields;

import lombok.Data;

@Data
public class SignatoryUpdateDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private Long authSignId;
	
	@NotNull
	@NotBlank
	@NotEmpty
	@Pattern(regexp="^[^0-9]+$", message="value can contain only alphabets and special chars+space") 
	private String name;
	
	private String lastName;
	
	private String otherName;
	
	private IdDetail idDetails;

	@NotNull
	@NotBlank
	@NotEmpty
	private String nationality;

	@NotNull
	private Long dob;
	
	private String countryOfBirth;
	
	private String countryOfStudy;
	
	private String countryOfResidence;
	
	private String residence;
	
	@Pattern(regexp = "[YN]", message = "value either Y or N")

	private String attachment;

	@NotNull
	@NotBlank
	@NotEmpty
	@Pattern(regexp = "[YN]", message = "value either Y or N")
	private String rfiFlagSignatory;

	private String rfiOtherNames;

	private String rfiCountryOfBirth;

	private String rfiCountryOfResidence;

	private String rfiCountryOfStudy;

	private String rfiProfession;

	private CustomerAddressDTO currentAddress;

	private CustomerAddressDTO permanentAddress;

	private Boolean isRfiRequired;

	private List<CustomerRFIFields> rfiFields;
	
	private String profession;
	
	private void writeObject(java.io.ObjectOutputStream stream)
	        throws IOException {
	    stream.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream stream)
	        throws IOException, ClassNotFoundException {
	    stream.defaultReadObject();
	}

}
