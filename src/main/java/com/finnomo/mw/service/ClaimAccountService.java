package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.ResponseDTO;

public interface ClaimAccountService {

	ResponseDTO claimAccount(HttpServletRequest request, ClaimAccountDTO claimAccountDTO, String api);

}
