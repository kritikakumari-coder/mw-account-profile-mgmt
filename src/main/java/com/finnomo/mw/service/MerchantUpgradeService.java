package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.MerchantUpgradeDto;
import com.finnomo.mw.dto.ResponseDTO;

public interface MerchantUpgradeService {

	ResponseDTO upgradeMerchant(HttpServletRequest request, MerchantUpgradeDto merchantUpgradeDto);

}
