package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreUpdateDto;

/**
 * @author sagar.kalra
 */

public interface StoreUpdateService {

	ResponseDTO updateStore(HttpServletRequest request, StoreUpdateDto storeUpdateDto);

}
