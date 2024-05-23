package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
public class StoreUpdateMasterDto {

	private CustomerProfile store;
	private CustomerProfile organization;
	private UserDetail userDetail;
	private CustomerAuth customerAuth;
	private Address address;
	private List<UserDetail> allUserDetails;

}
