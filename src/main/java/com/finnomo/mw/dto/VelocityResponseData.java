package com.finnomo.mw.dto;

import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VelocityResponseData {
	
	private CustomerProfile customerProfile;
	private CustomerWallet customerWallet;
	
}
