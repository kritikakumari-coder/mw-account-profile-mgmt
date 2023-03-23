/**
 * 
 */
package com.finnomo.mw.dto;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.model.CustomerProfile.AmlResponseStatus;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shiv1.pandey
 *
 */
@Getter
@Setter
@ToString
@Builder
public class AmlRfiResponseDataDTO {

	private String firstName;
	private String middleName;
	private String lastName;
	private String mobile;
	private KycStatus kycStatus;
	private AmlResponseStatus amlStatus;
	private Boolean accountStatus;
	private KycType kycType;
}
