package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdateKycDto;

/**
 * @author sagar.kalra
 */

public interface KycService {

	ResponseDTO updateKyc(HttpServletRequest request, UpdateKycDto updateKycDto);

}
