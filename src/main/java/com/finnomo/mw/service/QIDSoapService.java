package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;

import com.finnomo.mw.enums.ResidentIdType;

public interface QIDSoapService {

	ResponseEntity<Object> getQidDetails(HttpServletRequest request, String qid, ResidentIdType ridType);

}
