/**
 * 
 */
package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.GetCustomerHistoryDTO;
import com.finnomo.mw.dto.ResponseDTO;

/**
 * @author shiv1.pandey
 *
 */
public interface CustomerHistoryService {

	ResponseDTO getCustomerByAgent(HttpServletRequest request, GetCustomerHistoryDTO zentityLogDTO,
			Pageable pageable, String api);
}
