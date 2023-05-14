package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Store {
	
	private CustomerProfile customerProfile;
	private List<Address> customerAddressLst;
}
