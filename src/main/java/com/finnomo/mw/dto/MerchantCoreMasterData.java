package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.SubKyc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantCoreMasterData {

	private CustomerKyc customerKyc;

	private List<SubKyc> orgSubKycList;

}
