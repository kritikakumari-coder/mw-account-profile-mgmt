package com.finnomo.mw.dto;

import java.util.List;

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
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class CustomerProfilePagingDTO {

	private List<CustomerProfile> profiles;
	private Object pageData;

}
