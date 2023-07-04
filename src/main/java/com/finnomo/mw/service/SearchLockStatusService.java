package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchLockStatusDTO;

public interface SearchLockStatusService {

	ResponseDTO searchUserLockStatus(HttpServletRequest request, @Valid SearchLockStatusDTO searchLockStatusDto);

}
