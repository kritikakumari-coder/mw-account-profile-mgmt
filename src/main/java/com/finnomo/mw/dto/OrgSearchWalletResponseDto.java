package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.CustomerWallet;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@Builder
public class OrgSearchWalletResponseDto {

	private List<CustomerWallet> orgWallets;

}
