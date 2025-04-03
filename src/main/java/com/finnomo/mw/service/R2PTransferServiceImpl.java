package com.finnomo.mw.service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.EngagementConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.*;
import com.finnomo.mw.enums.NotificationChannels;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.R2PPaymentLink;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.R2PRepository;
import com.finnomo.mw.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.finnomo.mw.constants.ResponseCodeConstant.*;

@Slf4j
@Service
public class R2PTransferServiceImpl implements IR2PTransferService {

    public static final String REQUEST_SENT = "Request Sent";
    public static final String REQUEST_RECEIVED = "Request Received";
    @Value("${merchant.domain.uri.prefix}")
    private String uriPrefix;

    @Value("${merchant.payment.link}")
    private String paymentLink;

    @Value("${call.center.help.details}")
    private String customerCareHelp;

    @Value("${sms.call.center.help.details}")
    private String smscustomerCareHelp;

    @Value("${qcb.message.id.prefix}")
    private String qcbMessageIdPrefix;

    @Value("${appLink.ipay}")
    private String appLink;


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

    @Autowired
    CustomerProfileRepository customerProfileRepository;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

    @Autowired
    private Producer producer;

    public static final String DD_MM_YYYY_HH_MM_SS_AA = "dd-MM-yyyy hh:mm:ss aa";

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
        Long requesterCustomerIdFromHeader = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));

        log.info("customer Id from header : {}", requesterCustomerIdFromHeader);

        ResponseDTO transactionResponse = new ResponseDTO();
        R2PPaymentLinkDTO paymentLinkDTO;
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
            CustomerProfile senderCustomerProfile = customerProfileRepository
                    .findFirstByMobileAndUserTypeAndUserSubType(r2PRequestMoneyDto.getRequesteeMobileNumber(), UserType.CUSTOMER, UserSubType.SELF);
            log.info("fetched customer to by mobile for payment link : {}", senderCustomerProfile);

            R2PPaymentLink r2PPaymentLink = R2PPaymentLink.builder()
                    .requesterId(requesterCustomerIdFromHeader)
                    .requesteeId(senderCustomerProfile.getCustomerId())
                    .requestBody(r2PRequestMoneyDto.toString())
                    .amount(r2PRequestMoneyDto.getAmount())
                    .apiName(api)
                    .paymentUniqueCode(paymentCode)
                    .paymentLink(originalUrl.toString())
                    .shortPaymentLink(shortPaymentLink)
                    .linkUrlUniqueCode(urlUniqueCode)
                    .remarks(r2PRequestMoneyDto.getRemarks())
                    .status(R2PPaymentLink.Status.PENDING)
                    .isActive(true)
                    .requestMethod(request.getMethod())
                    .createdTime(DateUtility.getCurrentTimeStamp())
                    .updateTimeStamp(DateUtility.getCurrentTimeStamp())
                    .param1(r2PRequestMoneyDto.getFileIds()) // Param1 will be used to store the comma separated fileIds coming from the FE
                    .build();
            log.info("payment link entity builder : {}", r2PPaymentLink.toString());
            R2PPaymentLink savedPaymentLink = r2PRepository.save(r2PPaymentLink);
            log.info("payment link entity saved successfully! : {}", savedPaymentLink);

            log.info("payment short url : {} ", shortPaymentLink);
            paymentLinkDTO = R2PPaymentLinkDTO.builder()
                    .id(savedPaymentLink.getId())
                    .requesteeId(senderCustomerProfile.getCustomerId())
                    .status(savedPaymentLink.getStatus().name())
                    .requesteeName(senderCustomerProfile.getFirstName())
                    .requesteeMobile(senderCustomerProfile.getMobile())
                    .amount(savedPaymentLink.getAmount())
                    .paymentLink(savedPaymentLink.getPaymentLink())
                    .shortPaymentLink(savedPaymentLink.getShortPaymentLink())
                    .paymentUniqueCode(savedPaymentLink.getPaymentUniqueCode())
                    .param1(savedPaymentLink.getParam1())
                    .param2(savedPaymentLink.getParam2())
                    .requesteeName(senderCustomerProfile.getFirstName() + " " + senderCustomerProfile.getLastName())
                    .requesteeMobile(senderCustomerProfile.getMobile())
                    .remarks(savedPaymentLink.getRemarks())
                    .build();

            log.info("payment link entity saved successfully! : {}", paymentLinkDTO);

            // generate notifications
            sendPaymentLinkNotificationToRequestee(request, paymentLinkDTO);

        } catch (Exception exception) {
            log.info(" error occurred while creating payment link! : {}", exception.getMessage());
            transactionResponse = responseDTOBuilder.build(EXCEPTION_CODE);
            return transactionResponse;
        }
        transactionResponse = responseDTOBuilder.build(SUCCESS_CODE, paymentLinkDTO);
        return transactionResponse;

    }

    /**
     * This method updates the payment link status from pending to success, expire etc based on the transaction status.
     *
     * @param r2PRequestDto
     * @return
     * @author: Faizan Salamat
     */

    @Transactional
    @Override
    public ResponseDTO updatePaymentLinkStatus(R2PRequestDto r2PRequestDto) {
        ResponseDTO responseDTO = new ResponseDTO();
        log.info("cleaned status value : {}", r2PRequestDto.getStatus());
        if (isValidStatus(r2PRequestDto.getStatus().name())) {
            int result = r2PRepository.updatePaymentLinkStatus(r2PRequestDto.getStatus(), r2PRequestDto.getPaymentUniqueCode(), r2PRequestDto.getRemarks(), r2PRequestDto.getTxnId());
            entityManager.flush();
            if (result > 0) {
                responseDTO.setMessage("Payment Link Status Updated!");
                responseDTO.setStatus("Success");
                responseDTO.setStatusCode(SUCCESS_CODE);
                return responseDTO;
            }
            responseDTO.setMessage("Unable to Update Payment Link Status!");
            responseDTO.setStatus("Error");
            responseDTO.setStatusCode(FAILURE_CODE);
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
        if (status == null) {
            return false; // Null check (optional, if you expect null values)
        }
        try {
            // Simply check if the status is part of the enum by calling the .name() method.
            String statusFromEnum = R2PPaymentLink.Status.valueOf(status).toString(); // This will not throw an exception for valid enums
            log.info("status value returned from is validStatus() : {}", statusFromEnum);

            return !statusFromEnum.isEmpty();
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
                    link.setExpiryTimeStamp(DateUtility.getCurrentTimeStamp());
                    r2PRepository.save(link);
                    log.info("Expired link with payment link : {}", link.getPaymentLink());
                }
            }
        } catch (ParseException e) {
            log.error("Error occurred while expiring payment links ", ExceptionUtils.getStackTrace(e));
        }
        log.info("R2P payment link expiry successful");
    }

    /**
     * This method decodes the payment link by unique payment
     * code and returns all the information related to the payment link
     *
     * @param request
     * @param r2PRequestDto
     * @return
     * @author: Faizan Salamat
     */
    @Override
    public ResponseEntity<Object> decodePaymentCode(HttpServletRequest request, R2PRequestDto r2PRequestDto) {
        Long requestId = 0L;
        ResponseDTO responseDTO = null;
        try {
            requestId = Utility.getRequestId(request);
            log.info("Checking payment code : {} for request id : {}", r2PRequestDto.getPaymentUniqueCode(), requestId);
            // JPQL checks if the status is not equal to EXPIRED.
            Optional<R2PPaymentLink> paymentModel = r2PRepository.findByIsActiveAndNotIsExpiredAndPaymentUniqueCode(true, String.valueOf(R2PPaymentLink.Status.EXPIRED), r2PRequestDto.getPaymentUniqueCode());
            log.info("paymentModel returned from DB : {}", paymentModel);

            if (!paymentModel.isPresent()) {
                log.info("No data available for payment code : {}", r2PRequestDto.getPaymentUniqueCode());
                responseDTO = responseDTOBuilder.build(ResponseCodeConstant.INVALID_PAYMENT_LINK);
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            }
            CustomerProfile customerRequesteeProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(paymentModel.get().getRequesteeId(),UserType.CUSTOMER, UserSubType.SELF);
            log.info("customerRequesteeProfile : {} ", customerRequesteeProfile);

            CustomerProfile customerRequesterProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(paymentModel.get().getRequesterId(),UserType.CUSTOMER, UserSubType.SELF);
            log.info("customerRequesterProfile : {} ", customerRequesterProfile);

            if (ObjectUtils.isEmpty(customerRequesteeProfile) || ObjectUtils.isEmpty(customerRequesterProfile)) {
                log.info("No Customer profile found");
                responseDTO = responseDTOBuilder.build(ResponseCodeConstant.PROFILE_DOES_NOT_EXIST_CODE);
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            }
            R2PPaymentLinkDTO response = R2PPaymentLinkDTO.builder()
                    .id(paymentModel.get().getId())
                    .requesteeId(paymentModel.get().getRequesteeId())
                    .requesteeId(paymentModel.get().getRequesteeId())
                    .paymentUniqueCode(paymentModel.get().getPaymentUniqueCode())
                    .shortPaymentLink(paymentModel.get().getShortPaymentLink())
                    .createdTime(paymentModel.get().getCreatedTime())
                    .isActive(paymentModel.get().getIsActive()).isFavourite(paymentModel.get().getIsFavourite())
                    .linkUrlUniqueCode(paymentModel.get().getLinkUrlUniqueCode())
                    .requesterId(customerRequesterProfile.getCustomerId())
                    .requesterName(customerRequesterProfile.getFirstName() +" "+ customerRequesterProfile.getLastName())
                    .requesterMobile(customerRequesterProfile.getMobile())
                    .requesteeId(customerRequesteeProfile.getCustomerId())
                    .requesteeName(customerRequesteeProfile.getFirstName() +" "+ customerRequesteeProfile.getLastName())
                    .requesteeMobile(customerRequesteeProfile.getMobile())
                    .build();
            log.info("paymentLinkDto builder : {} ", response);
            log.info("Successfully decoded payment code : {} ", r2PRequestDto.getPaymentUniqueCode());
            responseDTO = responseDTOBuilder.build(SUCCESS_CODE, response);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (Exception e) {
            log.error("error while decoding payment code : {}", r2PRequestDto.getPaymentUniqueCode());
            responseDTO = responseDTOBuilder.build(EXCEPTION_CODE);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        }
    }

    /**
     * This method fetches all the payment links along with their statuses to
     * show in the transaction list screen on app side
     *
     * @param request
     * @return
     * @author: Faizan Salamat
     */
    @Override
    public ResponseDTO getAllPaymentLinksByRequesteeId(HttpServletRequest request) {
        ResponseDTO responseDTO = new ResponseDTO();
        Long customerId = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
        List<R2PPaymentLink> r2PPaymentLinkList = r2PRepository.findByRequesteeAndRequesterId(customerId);
        List<R2PPaymentLinkDTO> r2PPaymentLinkDTOList = new ArrayList<>();
        if (!r2PPaymentLinkList.isEmpty()) {
            log.info("r2PPaymentLinkList  : {} ", r2PPaymentLinkList);
            for (R2PPaymentLink r2PPaymentLink : r2PPaymentLinkList) {
                String paymentLinkTypeIdentifier = "To Receive";
                String requestText = "Request Sent";
                // if customerId is equal to requesteeId then the status will be 'To Pay' else the status would be 'To Receive'
                if (customerId.equals(r2PPaymentLink.getRequesteeId())) {
                    paymentLinkTypeIdentifier = "To Pay";
                    requestText = "Request Received";
                }
                CustomerProfile receiverCustomerProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(customerId, UserType.CUSTOMER, UserSubType.SELF);
                CustomerProfile senderCustomerProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(r2PPaymentLink.getRequesteeId(), UserType.CUSTOMER, UserSubType.SELF);
                R2PPaymentLinkDTO r2PPaymentLinkDTO = R2PPaymentLinkDTO.builder()
                        .id(r2PPaymentLink.getId())
                        .requesteeMobile(senderCustomerProfile.getMobile())
                        .requesteeId(senderCustomerProfile.getCustomerId())
                        .requesteeName(senderCustomerProfile.getFirstName() + " " + senderCustomerProfile.getLastName())
                        .requesterName(receiverCustomerProfile.getFirstName() + " " + receiverCustomerProfile.getLastName())
                        .requesterId(receiverCustomerProfile.getCustomerId())
                        .requesterMobile(receiverCustomerProfile.getMobile())
                        .paymentLink(r2PPaymentLink.getPaymentLink())
                        .linkUrlUniqueCode(r2PPaymentLink.getLinkUrlUniqueCode())
                        .shortPaymentLink(r2PPaymentLink.getShortPaymentLink())
                        .status(r2PPaymentLink.getStatus().name())
                        .paymentLinkTypeIdentifier(paymentLinkTypeIdentifier)
                        .paymentUniqueCode(r2PPaymentLink.getPaymentUniqueCode())
                        .createdTime(r2PPaymentLink.getCreatedTime())
                        .requestText(requestText)
                        .amount(r2PPaymentLink.getAmount())
                        .param1(r2PPaymentLink.getParam1()) // param1 contains fileIds of uploaded attachments
                        .param2(r2PPaymentLink.getParam2()) // param2 contains txnId. for the case of paid and partial paid only
                        .remarks(r2PPaymentLink.getRemarks())
                        .build();
                r2PPaymentLinkDTOList.add(r2PPaymentLinkDTO);
            }
        }
        log.info("r2PPaymentLinkListDto   : {} ", r2PPaymentLinkDTOList);
        return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLinkDTOList);
    }

    public void sendPaymentLinkNotificationToRequestee(HttpServletRequest request, R2PPaymentLinkDTO paymentLinkDTO) {
        // fetch sender profile
        CustomerProfile senderProfile = customerProfileRepository
                .findFirstByMobileAndUserTypeAndUserSubType(paymentLinkDTO.getRequesteeMobile(), UserType.CUSTOMER, UserSubType.SELF);
        log.info("sender profile - notification method()   : {} ", senderProfile);

        // fetch the receiver profile
        Long receiverCustomerIdFromHeader = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
        log.info("receiverCustomerIdFromHeader - notification method()   : {} ", receiverCustomerIdFromHeader);
        CustomerProfile receiverProfile = customerProfileRepository
                .findByCustomerIdAndUserTypeAndUserSubType(receiverCustomerIdFromHeader, UserType.CUSTOMER, UserSubType.SELF);
        log.info("receiver profile - notification method()   : {} ", receiverProfile);
        String linkCreationDateTime = DateUtility.getTimefromTimestamp(new Timestamp(System.currentTimeMillis()),
                DD_MM_YYYY_HH_MM_SS_AA);
        // For Payer
        Map<String, Object> payerMap = new HashMap<>();
        payerMap.put(EngagementConstants.CUST_NAME, senderProfile.getFirstName()+ " "+ senderProfile.getLastName());
        payerMap.put(EngagementConstants.RECEIVER_NAME, receiverProfile.getFirstName()+" "+ receiverProfile.getLastName());
        payerMap.put(EngagementConstants.DATE_TIME, linkCreationDateTime);
        payerMap.put(EngagementConstants.BRAND_NAME, "iPay");
        payerMap.put(EngagementConstants.RECEIVER_NUMBER, receiverProfile.getMobile());
        payerMap.put(EngagementConstants.TRANSACTION_REFERENCE_ID, Utility.getRequestId(request));
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE, customerCareHelp);
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE_SMS, smscustomerCareHelp);
        payerMap.put(EngagementConstants.APP_LINK, paymentLinkDTO.getShortPaymentLink());
        payerMap.put(EngagementConstants.AMOUNT, String.valueOf(paymentLinkDTO.getAmount()));
        log.info("payer map for notifications  - notification method()   : {} ", payerMap);

        // sending payment link in notification to the receiver
        QueueDTO queueDTO = QueueDTO.builder().customerId(receiverProfile.getCustomerId())
                .lang(senderProfile.getAppLanguage()).requestId(Utility.getRequestId(request))
                .notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap).build();
        log.info("Queue dto before pushing the notifications  - notification method()   : {} ", queueDTO);
        // send email, sms and in app notification to customer
        queueDTO.setCodeConstant(EngagementConstants.REQUEST_MONEY_PAYMENT_LINK_SUCCESS);
        producer.sendEmailAndSmsToTopic(queueDTO);
        log.info("send email and sms notifications  - notification method()");
        producer.sendInAppNotificationToTopic(queueDTO);
        log.info("send in app notifications  - notification method()");
    }


    private boolean matchesStatus(R2PPaymentLink link, PaymentLinkFilterRequest filter) {
        if (!filter.hasStatusFilter()) return true;
        return filter.getStatus().equalsIgnoreCase(link.getStatus().name());
    }

//    private boolean matchesRequestType(R2PPaymentLink link, Long customerId, PaymentLinkFilterRequest filter) {
//        if (!filter.hasRequestTypeFilter()) {
//            return true;
//        }
//
//        String rt = filter.getRequestType().trim();
//
//        // Validation check
//        if (!rt.equalsIgnoreCase(REQUEST_SENT) && !rt.equalsIgnoreCase(REQUEST_RECEIVED)) {
//            log.warn("Invalid request type: {}", rt);
//            return false;
//        }
//
//        // Normalize to title case for switch statement
//        if (rt.equalsIgnoreCase(REQUEST_SENT)) {
//            return customerId.equals(link.getRequesterId()); // "Sent" = user is the requester
//        } else {
//            return customerId.equals(link.getRequesteeId()); // "Received" = user is the requestee
//        }
//    }
//
//    private boolean matchesDateRange(R2PPaymentLink link, PaymentLinkFilterRequest filter) {
//         if (!filter.hasDateFilter()) return true;
//
//        try {
//            Timestamp created = link.getCreatedTime();
//            Date startDate = filter.getStartDate();
//            Date endDate = filter.getEndDateWithTime();
//
//            // Add null safety
//            if (startDate == null || endDate == null) return true;
//
//
//            return (created.equals(startDate) || (created.after(startDate)
//                    && created.before(endDate)) || created.equals(endDate));
//
//        } catch (Exception e) {
//            log.error("Date filtering error: {}", e.getMessage());
//            return false;
//        }
//    }


    /**
     * This method fetches all the payment links along with their statuses to
     * show in the transaction list screen on app side
     *
     * @param request
     * @param filterRequest
     * @return
     * @author: Faizan Salamat
     */
    @Override
    public ResponseDTO getAllPaymentLinksByRequesteeIdFilter(HttpServletRequest request, PaymentLinkFilterRequest filterRequest) {
        ResponseDTO responseDTO = new ResponseDTO();
        final String logPrefix = "PaymentLinkFilter";
        try {
            Long customerId = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
            log.info("{} Starting filtering process for customer: {}", logPrefix, customerId);
            log.info("{} Raw filter request: {}", logPrefix, filterRequest.toString());

            List<R2PPaymentLink> r2PPaymentLinkListByCustomerID = r2PRepository.findByRequesteeAndRequesterId(customerId);
            log.info("{} Found {} base records for customer", logPrefix, r2PPaymentLinkListByCustomerID.size());

            // Log filter parameters
            if (filterRequest.hasStatusFilter()) {
                log.info("{} Applying status filter: '{}'", logPrefix, filterRequest.getStatus());
            }
            if (filterRequest.hasRequestTypeFilter()) {
                log.info("{} Applying request type filter: '{}'", logPrefix, filterRequest.getRequestType());
            }
            if (filterRequest.hasDateFilter()) {
                log.info("{} Applying date range filter: {} to {}", logPrefix,
                        filterRequest.getStartDate(), filterRequest.getEndDate());
            }

            // Filtering process
            List<R2PPaymentLink> r2PPaymentLinkList = r2PPaymentLinkListByCustomerID.stream()
                    .filter(link -> {
                        boolean statusMatch = matchesStatus(link, filterRequest);
                        if(!statusMatch) log.info("{} Filtered out ID {} due to status mismatch", logPrefix, link.getId());
                        return statusMatch;
                    })
                    .filter(link -> {
                        boolean requestTypeMatch = matchesRequestType(link, customerId, filterRequest);
                        if(!requestTypeMatch) log.info("{} Filtered out ID {} due to request type mismatch", logPrefix, link.getId());
                        return requestTypeMatch;
                    })
                    .filter(link -> {
                        boolean dateMatch = matchesDateRange(link, filterRequest);
                        if(!dateMatch) log.info("{} Filtered out ID {} due to date range mismatch", logPrefix, link.getId());
                        return dateMatch;
                    })
                    .collect(Collectors.toList());

            log.info("{} Filtering complete. {} records remaining", logPrefix, r2PPaymentLinkList.size());
            log.info("{} Filtered IDs: {}", logPrefix, r2PPaymentLinkList.stream().map(R2PPaymentLink::getId).collect(Collectors.toList()));

            List<R2PPaymentLinkDTO> r2PPaymentLinkDTOList = new ArrayList<>();
            if (!r2PPaymentLinkList.isEmpty()) {
                log.info("{} Starting DTO conversion for {} records", logPrefix, r2PPaymentLinkList.size());
                for (R2PPaymentLink r2PPaymentLink : r2PPaymentLinkList) {
                    log.info("{} Processing payment link ID: {}", logPrefix, r2PPaymentLink.getId());

                    String paymentLinkTypeIdentifier = "To Receive";
                    String requestText = REQUEST_SENT;

                    if (customerId.equals(r2PPaymentLink.getRequesteeId())) {
                        paymentLinkTypeIdentifier = "To Pay";
                        requestText = REQUEST_RECEIVED;
                        log.info("{} ID {} classified as 'To Pay'", logPrefix, r2PPaymentLink.getId());
                    } else {
                        log.info("{} ID {} classified as 'To Receive'", logPrefix, r2PPaymentLink.getId());
                    }

                    // Profile lookup
                    log.info("{} Looking up customer profiles for ID {}", logPrefix, r2PPaymentLink.getId());
                    CustomerProfile receiverCustomerProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(customerId, UserType.CUSTOMER, UserSubType.SELF);
                    CustomerProfile senderCustomerProfile = customerProfileRepository.findByCustomerIdAndUserTypeAndUserSubType(r2PPaymentLink.getRequesteeId(), UserType.CUSTOMER, UserSubType.SELF);

                    if(receiverCustomerProfile == null || senderCustomerProfile == null) {
                        log.warn("{} Missing customer profile for ID {}. Receiver exists: {}, Sender exists: {}", logPrefix,
                                r2PPaymentLink.getId(),
                                receiverCustomerProfile != null,
                                senderCustomerProfile != null);
                    }

                    R2PPaymentLinkDTO r2PPaymentLinkDTO = R2PPaymentLinkDTO.builder()
                            .id(r2PPaymentLink.getId())
                            .requesteeMobile(senderCustomerProfile.getMobile())
                            .requesteeId(senderCustomerProfile.getCustomerId())
                            .requesteeName(senderCustomerProfile.getFirstName() + " " + senderCustomerProfile.getLastName())
                            .requesterName(receiverCustomerProfile.getFirstName() + " " + receiverCustomerProfile.getLastName())
                            .requesterId(receiverCustomerProfile.getCustomerId())
                            .requesterMobile(receiverCustomerProfile.getMobile())
                            .paymentLink(r2PPaymentLink.getPaymentLink())
                            .linkUrlUniqueCode(r2PPaymentLink.getLinkUrlUniqueCode())
                            .shortPaymentLink(r2PPaymentLink.getShortPaymentLink())
                            .status(r2PPaymentLink.getStatus().name())
                            .paymentLinkTypeIdentifier(paymentLinkTypeIdentifier)
                            .paymentUniqueCode(r2PPaymentLink.getPaymentUniqueCode())
                            .createdTime(r2PPaymentLink.getCreatedTime())
                            .requestText(requestText)
                            .amount(r2PPaymentLink.getAmount())
                            .param1(r2PPaymentLink.getParam1()) // param1 contains fileIds of uploaded attachments
                            .param2(r2PPaymentLink.getParam2()) // param2 contains txnId. for the case of paid and partial paid only
                            .remarks(r2PPaymentLink.getRemarks())
                            .build();

                    log.info("{} Created DTO for ID {}: {}", logPrefix, r2PPaymentLink.getId(), r2PPaymentLinkDTO);
                    r2PPaymentLinkDTOList.add(r2PPaymentLinkDTO);
                }
                log.info("{} Successfully converted {} records to DTOs", logPrefix, r2PPaymentLinkDTOList.size());
            } else {
                log.info("{} No records available after filtering", logPrefix);
            }

            return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLinkDTOList);
        } catch (NumberFormatException e) {
            log.error("{} Invalid customer ID format in header: {}", logPrefix, request.getHeader(ApplicationConstants.CUSTOMER_ID));
            return responseDTOBuilder.build(EXCEPTION_CODE, "Invalid customer ID format");
        } catch (Exception e) {
            log.error("{} Unexpected error processing request for customer {}: {}", logPrefix, null, e.getMessage(), e);
            return responseDTOBuilder.build(EXCEPTION_CODE, "Internal server error");
        }
    }

    private boolean matchesRequestType(R2PPaymentLink link, Long customerId, PaymentLinkFilterRequest filter) {
        if (!filter.hasRequestTypeFilter()) {
            log.info("No request type filter applied");
            return true;
        }

        String rt = filter.getRequestType().trim();
        log.info("Processing request type filter: {}", rt);

        if (!rt.equalsIgnoreCase(REQUEST_SENT) && !rt.equalsIgnoreCase(REQUEST_RECEIVED)) {
            log.warn("Invalid request type received: {}", rt);
            return false;
        }

        boolean isRequestSent = rt.equalsIgnoreCase(REQUEST_SENT);
        boolean match = isRequestSent ?
                customerId.equals(link.getRequesterId()) :
                customerId.equals(link.getRequesteeId());

        log.info("Request type match check - Link ID: {}, Expected: {}, Actual Requester: {}, Actual Requestee: {}, Match: {}",
                link.getId(),
                isRequestSent ? "Requester" : "Requestee",
                link.getRequesterId(),
                link.getRequesteeId(),
                match);

        return match;
    }

    private boolean matchesDateRange(R2PPaymentLink link, PaymentLinkFilterRequest filter) {
        if (!filter.hasDateFilter()) {
            log.info("No date filter applied");
            return true;
        }

        try {
            Timestamp created = link.getCreatedTime();
            Date startDate = filter.getStartDate();
            Date endDate = filter.getEndDateWithTime();

            log.info("Date filter check - Link ID: {}, Created: {}, Start: {}, End: {}",
                    link.getId(), created, startDate, endDate);

            if (created == null) {
                log.warn("Link ID {} has null created time - excluding from results", link.getId());
                return false;
            }

            if (startDate == null || endDate == null) {
                log.warn("Invalid date filter parameters - start: {}, end: {}", startDate, endDate);
                return true;
            }

            boolean matches = created.after(startDate) && created.before(endDate) ||
                    created.equals(startDate) ||
                    created.equals(endDate);

            log.info("Date match result for ID {}: {}", link.getId(), matches);
            return matches;

        } catch (Exception e) {
            log.error("Date filtering error for link ID {}: {}", link.getId(), e.getMessage(), e);
            return false;
        }
    }

}
