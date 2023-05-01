package com.finnomo.mw.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.ResponseWithPageDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
public class ResponseDTOBuilder {

	@JsonIgnore
	@Autowired
	@Qualifier("api")
	private MessageService messageService;
	
	@Autowired
	private CoreUtil coreUtil;
	public static final String DD_MM_YYYY_HH_MM_SS_AA = "dd-MM-yyyy hh:mm:ss aa";

	public static final String DD_MM_YYYY = "dd-MM-yyyy";

	public ResponseDTO build(int statusCode) {
		ResponseDTO resp = new ResponseDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(messageService.getMessage(String.valueOf(statusCode)));
		resp.setStatus(getResponseStatus(statusCode));
		return resp;
	}

	public ResponseDTO build(int statusCode, String message) {
		ResponseDTO resp = new ResponseDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(message);
		resp.setStatus(getResponseStatus(statusCode));
		return resp;
	}

	public ResponseDTO build(int statusCode, Object data) {
		ResponseDTO resp = new ResponseDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(messageService.getMessage(String.valueOf(statusCode)));
		resp.setData(data);
		resp.setStatus(getResponseStatus(statusCode));
		return resp;
	}

	public ResponseDTO build(int statusCode, Object[] args) {
		ResponseDTO resp = new ResponseDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(messageService.getMessage(String.valueOf(statusCode), args));
		resp.setStatus(getResponseStatus(statusCode));
		return resp;
	}

	public ResponseDTO build(int statusCode, Object data, Object[] args) {
		ResponseDTO resp = new ResponseDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(messageService.getMessage(String.valueOf(statusCode), args));
		resp.setData(data);
		resp.setStatus(getResponseStatus(statusCode));

		return resp;
	}
	
	public ResponseWithPageDTO build(int statusCode, Object data, Object pageData) {
		ResponseWithPageDTO resp = new ResponseWithPageDTO();
		resp.setStatusCode(statusCode);
		resp.setMessage(messageService.getMessage(String.valueOf(statusCode)));
		resp.setData(data);
		resp.setPageData(pageData);
		resp.setStatus(getResponseStatus(statusCode));
		return resp;
	}

	private String getResponseStatus(int statusCode) {
		if (statusCode >= ResponseCodeConstant.SUCCESS_CODE) {
			return ResponseConstant.SUCCESS_STATUS;
		} else {
			return ResponseConstant.FAILURE_STATUS;
		}
	}

}
