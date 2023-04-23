package com.finnomo.mw.dto;

import java.io.Serializable;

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
@Builder
@ToString
public class MobileEmailUpdateDTO implements Serializable {

	private static final long serialVersionUID = 5465507570326862144L;

	private String email;
	private String mobile;
//	No need to take it as requestBody
//	for BO from Header
	private Long customerId;
	private CustomerProfile customerProfile;

}
