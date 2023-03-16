package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;

public interface FetchUserService {

	void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData);

}
