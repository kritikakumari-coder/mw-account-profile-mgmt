package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.enums.UserSubType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StoreWalletDTO {

	private List<String> organisationCodeList;
	private List<String> storeCodeList;
	private String nationality;
	private List<UserSubType> userSubTypeList;
}
