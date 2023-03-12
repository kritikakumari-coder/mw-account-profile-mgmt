package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.DelinkRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;

public interface DelinkCustomerAccountService {
	
	ResponseDTO delinkCustomerAccount(HttpServletRequest request, DelinkRequestDTO delinkRequestDTO, String api);

}
