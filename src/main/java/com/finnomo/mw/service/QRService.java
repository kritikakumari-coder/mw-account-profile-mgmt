package com.finnomo.mw.service;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.dto.ResponseDTO;

public interface QRService {


	ResponseDTO generateQRCode(HttpServletRequest request,  QrDTO qrDTO, String api, Map<String, String> headers);

	ResponseDTO parseQRCode(HttpServletRequest request, QrDTO qrDTO,String api,Map<String, String> headers);

	ResponseDTO fetchKarawaQRCodeDetailsV2(HttpServletRequest request, QrDTO qrCodeDTO, String api, Long requestID,Long customerId);
}
