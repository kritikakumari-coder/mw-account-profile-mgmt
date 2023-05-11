package com.finnomo.mw.dto;

import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSearchMasterDataObject extends SearchMasterDataObject {

	private CustomerProfile customerProfile;

}
