package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;

public interface MOIValidationService {
	ResponseDTO getQidDetailsFromSoapAPI(HttpServletRequest request, Long requestId, String qid, String apiName);

	default Integer getSoapErrorCodeMapping(String soapErrorCode) {
		if ("1".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_GENERIC_CODE;

		else if ("997".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_ECR_WEB_SRVC_CODE;

		else if ("999".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_INTERNAL_ERR_CODE;

		else if ("BUS_PAR_00".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_ID_NOT_FOUND_CODE;

		else if ("BUS_PAR_01".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_ID_HOLDER_DECEASED_CODE;

		else if ("BUS_PAR_02".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_ID_INVALID_CODE;

		else if ("BUS_PAR_03".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_DOCUMENT_INVALID_CODE;

		else if ("20098".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_MSISDN_NOT_ACTIVE;

		else if ("20099".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_MSISDN_NOT_FOUND_CODE;
		else if ("20100".equalsIgnoreCase(soapErrorCode))
			return ResponseCodeConstant.SOAP_ERR_INVALID_INPUT_CODE;
		else
			return ResponseCodeConstant.SOAP_ERROR_CODE;
	}
}