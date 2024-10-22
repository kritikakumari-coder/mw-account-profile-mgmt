package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;

import javax.servlet.http.HttpServletRequest;

public interface UtilityPartnerBillFetch {
    void fetchPartnerBillDetails(HttpServletRequest request, SearchDto searchDto, ResponseDTO responseDto);
}
