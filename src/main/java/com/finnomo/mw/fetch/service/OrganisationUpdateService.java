package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ResponseDTO;

public interface OrganisationUpdateService {

	ResponseDTO viewOrgUpdatedDetails(HttpServletRequest request, FetchDto fetchDto,String api);

}
