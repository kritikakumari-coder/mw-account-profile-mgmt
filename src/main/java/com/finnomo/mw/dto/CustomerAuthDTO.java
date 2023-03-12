package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.model.CustomerAuth.UsernameDetail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAuthDTO implements Serializable {

	private static final long serialVersionUID = -6130667956191526025L;

	private Long userDetailId;
	private Long customerId;
	private String username;
	private String password;
	private UsernameDetail recentlyUsedUsername;
	private Boolean isEnabled;
	

}
