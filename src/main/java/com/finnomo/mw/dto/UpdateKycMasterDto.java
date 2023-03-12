package com.finnomo.mw.dto;

import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class UpdateKycMasterDto {

	private CustomerProfile customerProfile;
	private CustomerKyc customerKyc;

}
