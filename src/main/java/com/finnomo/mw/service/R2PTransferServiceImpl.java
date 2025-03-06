package com.finnomo.mw.service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.R2PRequestMoneyDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.R2PPaymentLink;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.repo.R2PRepository;
import com.finnomo.mw.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;

@Slf4j
@Service
public class R2PTransferServiceImpl implements IR2PTransferService {

    @Value("${merchant.domain.uri.prefix}")
    private String uriPrefix;

    @Value("${merchant.payment.link}")
    private String paymentLink;

    @Autowired
    WebClientUtility webClientUtility;

    @Autowired
    R2PRepository r2PRepository;

    @Autowired
    private MerchantPaymentLinkUtil merchantPaymentLinkUtil;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    TransactionConfigurationServiceImpl transactionConfigurationService;

    /**
     * This method generated a payment link for R2P transfer using existing merhcnatPaymentLink Util
     *
     * @param api
     * @param request
     * @param r2PRequestMoneyDto
     * @return
     * @author: Faizan Salamat
     */
    @Transactional
    @Override
    public ResponseDTO createPaymentLink(String api, HttpServletRequest request, R2PRequestMoneyDto r2PRequestMoneyDto) {
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO transactionResponse = new ResponseDTO();
        try {
            //Payment link is generated same as it is generated for merchant.
            String paymentCode = merchantPaymentLinkUtil.generatePaymentCode();
            while (r2PRepository.findByPaymentUniqueCodeAndIsActive(paymentCode, true) != null)
                paymentCode = merchantPaymentLinkUtil.generatePaymentCode();
            log.info("payment code : {}", paymentCode);
            String shortPaymentLink = merchantPaymentLinkUtil.generatePaymentLink(paymentCode, request);
            String urlUniqueCode = shortPaymentLink.replaceAll(uriPrefix + "/", "");
            StringBuilder originalUrl = new StringBuilder();
            originalUrl.append(paymentLink);
            originalUrl.append("s=" + paymentCode);
            log.info("payment link : {}", originalUrl);
            R2PPaymentLink r2PPaymentLink = R2PPaymentLink.builder()
                    .requesterId(Utility.getCustomerIdFromRequest(request))
                    .requestBody(r2PRequestMoneyDto.toString())
                    .amount(r2PRequestMoneyDto.getAmount())
                    .apiName(api)
                    .paymentLink(originalUrl.toString())
                    .shortPaymentLink(shortPaymentLink)
                    .linkUrlUniqueCode(urlUniqueCode)
                    .agentComment(r2PRequestMoneyDto.getRemarks())
                    .status(R2PPaymentLink.Status.PENDING)
                    .isActive(true)
                    .requestMethod(request.getMethod())
                    .createdTime(DateUtility.getCurrentTimeStamp())
                    .updateTimestamp(DateUtility.getCurrentTimeStamp())
                    .param1(r2PRequestMoneyDto.getFileIds()) // Param1 will be used to store the comma separated fileIds coming from the FE
                    .build();
            log.info("payment link entity builder : {}", r2PPaymentLink.toString());
            R2PPaymentLink savedPaymentLink = r2PRepository.save(r2PPaymentLink);
            log.info("payment link entity saved successfully! : {}", savedPaymentLink);

            r2PRequestMoneyDto.setPaymentLink(originalUrl.toString());
            r2PRequestMoneyDto.setShortPaymentLink(shortPaymentLink);
            // initiate transaction is being called from mw-payment service.
            log.info("r2PRequestMoneyDto final object to be send to mw-payment service : {}", r2PRequestMoneyDto);
            transactionResponse = webClientUtility
                    .initiateR2PTransfer(request, r2PRequestMoneyDto, api);

            log.info("response from mw-payment service : {}", transactionResponse.toString());
        } catch (Exception exception) {
            log.info(" error occurred while creating payment link! : {}", exception.getMessage());
        }
        return transactionResponse;

    }

    /**
     * This method updates the payment link status from pending to success, expire etc based on the transaction status.
     *
     * @param status
     * @param paymentUniqueCode
     * @return
     * @author: Faizan Salamat
     */

    @Transactional
    @Override
    public ResponseDTO updatePaymentLinkStatus(String status, String paymentUniqueCode) {
        ResponseDTO responseDTO = new ResponseDTO();
        if (isValidStatus(status)) {
            int result = r2PRepository.updatePaymentLinkStatus(status, paymentUniqueCode);
            entityManager.flush();
            if (result > 0) {
                responseDTO.setMessage("Payment Link Status Updated!");
                responseDTO.setStatus("Success");
                responseDTO.setStatusCode(200);
                return responseDTO;
            }
            responseDTO.setMessage("Unable to Update Payment Link Status!");
            responseDTO.setStatus("Error");
            responseDTO.setStatusCode(200);
            return responseDTO;
        }
        return responseDTO;
    }

    /**
     * This method validates the status from the frontend.
     *
     * @param status
     * @return
     * @author: Faizan Salamat
     */
    public boolean isValidStatus(String status) {
        try {
            R2PPaymentLink.Status.valueOf(status);  // This will throw an exception if the status is invalid
            return true;
        } catch (IllegalArgumentException e) {
            return false;  // Status is not part of the enum
        }
    }

    /**
     * This method expires existing inActive payment links
     *
     * @author: Faizan Salamat
     */
    @Override
    public void expirePaymentLink() {
        String pattern = "dd-MM-yy";
        SimpleDateFormat obj = new SimpleDateFormat(pattern);
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dtFormat = DateTimeFormatter.ofPattern(pattern);
        String systemDate = now.format(dtFormat);
        try {
            TransactionConfiguration transactionConfiguration = transactionConfigurationService.findTransactionByTransactionType("REQUEST_MONEY");
            Calendar cal = Calendar.getInstance();
            cal.setTime(obj.parse(systemDate));
            cal.add(Calendar.DAY_OF_MONTH, (int) -transactionConfiguration.getExpiryDays());
            String dateBefore = obj.format(cal.getTime());
            log.info("Deactivating payment links generated before : {}", dateBefore);
            List<R2PPaymentLink> listLink = r2PRepository.findByCreatedTime(new SimpleDateFormat("dd-MM-yy").parse(dateBefore));
            if (!listLink.isEmpty()) {
                log.info("Records fetched : {}", listLink.size());
                for (R2PPaymentLink link : listLink) {
                    log.info("Expiring link with payment link : {}", link.getPaymentLink());
                    link.setStatus(R2PPaymentLink.Status.EXPIRED);
                    r2PRepository.save(link);
                    log.info("Expired link with payment link : {}", link.getPaymentLink());
                }
            }
        } catch (ParseException e) {
            log.error("Error occurred while expiring payment links ", ExceptionUtils.getStackTrace(e));
        }
        log.info("R2P payment link expiry successful");
    }
}
