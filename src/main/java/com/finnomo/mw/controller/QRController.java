package com.finnomo.mw.controller;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.finnomo.mw.util.Utility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.QRCodeAttributes;
import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.QRService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.QR)
@Slf4j
public class QRController {

    @Autowired
    private QRService qrService;

    @PostMapping(APIConstants.GENERATE)
    @ApiOperation(value = "This API is used to generate  the static/dynamic QR code.")
    @ApiResponses({@ApiResponse(code = 20000, message = "SUCCESS", response = QrDTO.class),
            @ApiResponse(code = 4001, message = "FAILURE", response = ResponseDTO.class),
            @ApiResponse(code = 5000, message = "EXCEPTION", response = ResponseDTO.class)})
    public ResponseEntity<Object> generateQRCode(HttpServletRequest request, @Valid @RequestBody QrDTO qrDTO,
                                                 @RequestHeader Map<String, String> headers, HttpServletResponse response) {
        String api = APIConstants.API_VERSIONING + APIConstants.QR + APIConstants.GENERATE;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO responseDTO = qrService.generateQRCode(request, qrDTO, api, headers);
        log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
                responseDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

    @PostMapping(value = {APIConstants.PARSE})
    @ApiOperation(value = "This API is used to parse the QR TLS string.")
    @ApiResponses({@ApiResponse(code = 20000, message = "SUCCESS", response = QRCodeAttributes.class),
            @ApiResponse(code = 4001, message = "FAILURE", response = ResponseDTO.class),
            @ApiResponse(code = 5000, message = "EXCEPTION", response = ResponseDTO.class)})
    public ResponseEntity<Object> parseQRCode(HttpServletRequest request, HttpServletResponse response,
                                              @Valid @RequestBody QrDTO qrDTO, @RequestHeader Map<String, String> headers) {
        String api = APIConstants.API_VERSIONING + APIConstants.QR + APIConstants.PARSE;
        Long customerId = Utility.getCustomerId(request);
        Long requestID = Utility.getRequestId(request);
        log.info(ApplicationConstants.LOG_PREFIX + ", data: {}", api, requestID, customerId, qrDTO);
//        ResponseDTO responseDTO = qrService.parseQRCode(request, qrDTO, api, headers);
        ResponseDTO responseDTO = qrService.getValidQRResponse(request, qrDTO, headers, api, requestID, customerId);
        log.info(ApplicationConstants.LOG_PREFIX + ", Data : {}", api, requestID, customerId, responseDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

    @PostMapping(value = {APIConstants.PARSE_QRCODE_V2})
    @ApiOperation(value = "This API is used to parse the QR TLS string  in  Mobile Money application.")
    @ApiResponses({@ApiResponse(code = 20000, message = "SUCCESS", response = QRCodeAttributes.class),
            @ApiResponse(code = 4001, message = "FAILURE", response = ResponseDTO.class),
            @ApiResponse(code = 5000, message = "EXCEPTION", response = ResponseDTO.class)})
    public ResponseEntity<Object> parseQRCodeV2(HttpServletRequest request, @Valid @RequestBody QrDTO qrCodeDTO,
                                                @RequestHeader Map<String, String> headers) {

        Long customerId = Utility.getCustomerId(request);
        Long requestID = Utility.getRequestId(request);
        ResponseDTO responseDTO = null;
        String api = APIConstants.PARSE_QRCODE_V2;
        log.info(ApplicationConstants.LOG_PREFIX + ", data: {}", APIConstants.PARSE_QRCODE_V2, requestID, customerId, qrCodeDTO);

        String apiQRCode = qrCodeDTO.getQrCode();
        if (apiQRCode.contains(ApplicationConstants.KARWA_QRCODE_URL_CHECK)) {

            log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for Karwa QRCode", APIConstants.PARSE_QRCODE_V2, requestID, customerId);
            responseDTO = qrService.fetchKarawaQRCodeDetailsV2(request, qrCodeDTO, APIConstants.PARSE_QRCODE_V2, requestID, customerId);
        } else {
            log.info(ApplicationConstants.LOG_PREFIX + " Starting flow for Generic QrCode", api, requestID, customerId);
            responseDTO = qrService.parseQRCode(request, qrCodeDTO, APIConstants.PARSE_QRCODE_V2, headers);
        }

        log.info(ApplicationConstants.LOG_PREFIX + ", Data : {}", APIConstants.PARSE_QRCODE_V2, requestID, customerId, responseDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

}
