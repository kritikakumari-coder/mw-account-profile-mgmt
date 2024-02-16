package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.OrgImageUploadDTO;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;

/**
 * @author sagar.kalra
 */

public interface OrgUpdateService {

	ResponseDTO orgUpdate(HttpServletRequest request, OrgUpdateDto orgUpdateDto);

	ResponseDTO orgUpdateAccountType(HttpServletRequest request, @Valid OrgUpdateDetailDto orgUpdateDetailDto);
	
	ResponseDTO compareData(HttpServletRequest request, Long ticketId);

	ResponseDTO fetchNewOrgImages(HttpServletRequest request, @Valid OrgImageUploadDTO orgImageUploadDTO, String api);

}
