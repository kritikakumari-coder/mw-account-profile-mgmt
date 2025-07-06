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
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.MerchantPaymentLinkUtil;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.finnomo.mw.constants.ApplicationConstants.NO_DATA_FOUND;
import static com.finnomo.mw.constants.ApplicationConstants.R2P_PAYMENT;
import static com.finnomo.mw.constants.EngagementConstants.REQUEST_MONEY_PAYMENT_LINK_REJECTED;
import static com.finnomo.mw.constants.ResponseCodeConstant.*;
import static com.finnomo.mw.constants.ResponseConstant.R2P_REQUESTS_EXCEEDED;
import static com.finnomo.mw.enums.TransactionType.REQUEST_MONEY;
import static com.finnomo.mw.model.R2PPaymentLink.Status.REJECTED;

@Slf4j
@Service
public class R2PTransferServiceImpl implements IR2PTransferService {

    @Value("${call.center.help.details}")
    private String customerCareHelp;

    @Value("${sms.call.center.help.details}")
    private String smscustomerCareHelp;

    @Value("${r2p.deep.link}")
    private String deepLink;

    @Autowired
    R2PRepository r2PRepository;

//    @Autowired
//    MWPaymentRepository mwPaymentRepository;

    @Autowired
    private MerchantPaymentLinkUtil merchantPaymentLinkUtil;

    @Autowired
    TransactionConfigurationServiceImpl transactionConfigurationService;

    @Autowired
    CustomerProfileRepository customerProfileRepository;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

    @Autowired
    private Producer producer;

    public static final String DD_MM_YYYY_HH_MM_SS_AA = "dd-MM-yyyy hh:mm:ss aa";

    public static final String REQUEST_SENT = "Request Sent";

    public static final String REQUEST_RECEIVED = "Request Received";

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
        Long linkCreatorCustomerID = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
        log.info("customer Id from header : {}", linkCreatorCustomerID);
        ResponseDTO transactionResponse = new ResponseDTO();
        R2PPaymentLinkDTO paymentLinkDTO;
        try {

            //Payment link is generated same as it is generated for merchant.
            String paymentCode = merchantPaymentLinkUtil.generatePaymentCode();
            while (r2PRepository.findByPaymentUniqueCodeAndIsActive(paymentCode, true) != null)
                paymentCode = merchantPaymentLinkUtil.generatePaymentCode();
            log.info("payment code : {}", paymentCode);


            CustomerProfile linkCreatorCustomerProfile = getCustomerProfile(linkCreatorCustomerID); //link creator

            CustomerProfile payerCustomerProfile = getCustomerProfileByMobileNo(r2PRequestMoneyDto.getRequesteeMobileNumber());//payerDetails

            log.info("fetched customer to by mobile for payment link : {}", payerCustomerProfile);

            R2PPaymentLink r2PPaymentLink = R2PPaymentLink.builder()
                    .requesterId(linkCreatorCustomerID) //who ask for Moneey --> Link creator
                    .requesteeId(payerCustomerProfile.getCustomerId()) //who will pay the amount
                    .requestBody(r2PRequestMoneyDto.toString())
                    .amount(r2PRequestMoneyDto.getAmount())
                    .apiName(api)
                    .paymentUniqueCode(paymentCode)
                    .deepLink(deepLink)
                    .requesterRemarks(r2PRequestMoneyDto.getRemarks())
                    .status(R2PPaymentLink.Status.PENDING)
                    .isActive(true)
                    .requestMethod(request.getMethod())
                    .createdTime(DateUtility.getCurrentTimeStamp())
                    .param1(r2PRequestMoneyDto.getFileIds()) // Param1 will be used to store the comma separated fileIds coming from the FE
                    .build();
            log.info("payment link entity builder : {}", r2PPaymentLink.toString());
            R2PPaymentLink savedPaymentLink = r2PRepository.saveAndFlush(r2PPaymentLink);
            log.info("payment link entity saved successfully! : {}", savedPaymentLink);

            paymentLinkDTO = R2PPaymentLinkDTO.builder()
                    .id(savedPaymentLink.getId())
                    .requesteeId(payerCustomerProfile.getCustomerId()) //requesteeId  who will pay the amount
                    .status(savedPaymentLink.getStatus().name())
                    .requesteeName(payerCustomerProfile.getFirstName())
                    .requesteeMobile(payerCustomerProfile.getMobile())
                    .deepLink(deepLink)
                    .amount(savedPaymentLink.getAmount())
                    .paymentUniqueCode(savedPaymentLink.getPaymentUniqueCode())
                    .param1(savedPaymentLink.getParam1())
                    .param2(savedPaymentLink.getParam2())
                    .requesterName(linkCreatorCustomerProfile.getFirstName() + " " + linkCreatorCustomerProfile.getLastName())
                    .requesterMobile(linkCreatorCustomerProfile.getMobile())
                    .requesterRemarks(savedPaymentLink.getRequesterRemarks())
                    .requesteeRemarks(savedPaymentLink.getRequesteeRemarks())
                    .build();

            log.info("payment link entity saved successfully! : {}", paymentLinkDTO);

            // generate notifications
            sendPaymentLinkNotificationToLinkCreatorAndPayer(request, paymentLinkDTO);

        } catch (Exception exception) {
            log.info(" error occurred while creating payment link! : {}", exception.getMessage());
            transactionResponse = responseDTOBuilder.build(EXCEPTION_CODE);
            return transactionResponse;
        }
        transactionResponse = responseDTOBuilder.build(SUCCESS_CODE, paymentLinkDTO);
        return transactionResponse;

    }

    @Override
    public ResponseDTO isValidStatusForR2PRequestCreation(HttpServletRequest request) {

        try {
            Long linkCreatorCustomerID = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
            log.info("Checking active R2P links for customer ID: {} on date: {}", linkCreatorCustomerID, new Date());
            List<R2PPaymentLink> r2PPaymentLinks = r2PRepository.findActiveLinksTodayByRequesterId(linkCreatorCustomerID);
            log.info("Active R2P links for customer ID: {} are: {}", linkCreatorCustomerID, r2PPaymentLinks);
            TransactionConfiguration transactionConfiguration = transactionConfigurationService.findTransactionByTransactionType("REQUEST_MONEY");
            log.info("Transaction Config: Req/Day={}, IsActive={}", transactionConfiguration.getRequestPerDay(), transactionConfiguration.getIsActive());
            R2PPaymentStatusDTO r2PPaymentStatusDTO = new R2PPaymentStatusDTO();
            int allowedRequests = Math.toIntExact(transactionConfiguration.getRequestPerDay());
            int currentRequests = r2PPaymentLinks.size();
            log.info("Daily limit exceeded. Allowed: {}, Current: {}", allowedRequests, currentRequests);
            if (currentRequests > allowedRequests) {
                log.error("Daily limit exceeded. Allowed: {}, Current: {}", allowedRequests, currentRequests);
                r2PPaymentStatusDTO.setAllowed(false);
                r2PPaymentStatusDTO.setMessage(R2P_REQUESTS_EXCEEDED);
                return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentStatusDTO);
            }
            r2PPaymentStatusDTO.setAllowed(true);
            r2PPaymentStatusDTO.setMessage("You can proceed with the request money link creation");
            return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentStatusDTO);
        } catch (Exception exception) {
            log.info("Error occurred while checking payment link creation status : {}", exception.getMessage());
            return responseDTOBuilder.build(EXCEPTION_CODE);
        }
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
        log.info("r2p request dto : {}", r2PRequestDto);
        if (isValidStatus(r2PRequestDto.getStatus().name())) {
            try {
                Optional<R2PPaymentLink> r2PPaymentLinkWithPendingStatus = r2PRepository.findFirstByPaymentUniqueCodeAndStatus(R2PPaymentLink.Status.PENDING, r2PRequestDto.getPaymentUniqueCode());
                if (r2PPaymentLinkWithPendingStatus.isPresent()) {
                    R2PPaymentLink r2pPendingPaymentLinkFromDB = r2PPaymentLinkWithPendingStatus.get();
                    log.info("R2P PaymentLink with Pending status from DB {}", r2pPendingPaymentLinkFromDB);
                    if (r2pPendingPaymentLinkFromDB.getParam2() != null && !r2pPendingPaymentLinkFromDB.getParam2().isEmpty()) {
                        String concatinatedParam3 = r2pPendingPaymentLinkFromDB.getParam3() + "," + r2pPendingPaymentLinkFromDB;
                        int updated = r2PRepository.updatePaymentDataIntoParam3(R2PPaymentLink.Status.PENDING, r2PRequestDto.getPaymentUniqueCode(), concatinatedParam3);
                        log.info("Payment is Already done but it failed Previously so we store R2PpaymentLink object in param3 : {} ", updated);
                    }
                }
            } catch (Exception e) {
                log.error("Param3 containing R2PLinkDataHistory is too large for PaymentUniqueCode {} Exception", r2PRequestDto.getPaymentUniqueCode(), e);
            }
            Timestamp currentTimeStamp = DateUtility.getCurrentTimeStamp();
            //for all other scnerio pending,partial/paid/reject
            int result = r2PRepository.updatePaymentLinkStatus(r2PRequestDto.getStatus(),
                    r2PRequestDto.getPaymentUniqueCode(), r2PRequestDto.getRemarks(),
                    r2PRequestDto.getTxnId(), r2PRequestDto.getTransactionStatus(),
                    currentTimeStamp,
                    currentTimeStamp);
            log.info("Updated Payment Link Row count : {}", result);
            if (result > 0) {
                if (r2PRequestDto.getStatus() == REJECTED) {
                    log.info("Payment link rejected by the payer");
                    sendPaymentLinkRejectNotificationToLinkCreator(r2PRequestDto);
                    log.info("Payment link rejected notification sent to the requester {}", r2PRequestDto.getStatus());
                }

                return responseDTOBuilder.build(SUCCESS_CODE, "Payment Link Status Updated");
            }
            return responseDTOBuilder.build(FAILURE_CODE, "Unable to Update Payment Link Status");
        }
        return responseDTO;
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
    public ResponseDTO updateTransactionStatus(R2PRequestDto r2PRequestDto) {
        log.info("r2p request dto : {}", r2PRequestDto);
        try {

            int result = r2PRepository.updateTransactionStatus(r2PRequestDto.getStatus(),
                    r2PRequestDto.getTxnId(), r2PRequestDto.getTransactionStatus(), DateUtility.getCurrentTimeStamp());
            log.info("Updated Payment Link Row count : {}", result);
            if (result > 0) {
                return responseDTOBuilder.build(SUCCESS_CODE, "Transaction Status is updated in R2P  Link Table");
            }
        } catch (Exception e) {
            log.error("Unable to Update Transaction Status in R2P Link Table {} Exception", r2PRequestDto.getPaymentUniqueCode(), e);
            return responseDTOBuilder.build(EXCEPTION_CODE);
        }
        return responseDTOBuilder.build(FAILURE_CODE, "Unable to update Transaction Status in R2P Table");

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
     * Scheduled job to expire payment links that have been in PENDING status for longer than the configured expiry period.
     * The job runs daily at midnight.
     *
     * @return
     */

    @Async
    public ResponseDTO expirePaymentLink() {
        try {
            // Retrieve the configuration for REQUEST_MONEY transactions.
            TransactionConfiguration config = transactionConfigurationService.findTransactionByTransactionType("REQUEST_MONEY");
            log.info("Configuration found for REQUEST_MONEY: {}", config);

            // Get the expiry days from configuration
            Long expiryDays = config.getExpiryDays();
            log.info("Configuration found for REQUEST_MONEY: expiryDays = {}", expiryDays);

            // Calculate the threshold timestamp. Any payment link created before (now - expiryDays) should be expired.
            LocalDateTime threshold = LocalDateTime.now().minusDays(expiryDays);
            log.info("Expiring payment links created before: {}", threshold);

            // Find all pending links with a createdTime before the threshold.
            List<R2PPaymentLink> pendingLinks = r2PRepository.findByStatusAndCreatedTimeBeforeAndParam2IsNull(
                    R2PPaymentLink.Status.PENDING, Timestamp.valueOf(threshold)
            );
            log.info("Pending r2p payment Links {}", pendingLinks);
            if (pendingLinks.isEmpty()) {
                log.info("No payment links found for expiration");
            } else {
                log.info("Found {} Pending payment links to expire", pendingLinks.size());
                pendingLinks.forEach(link -> {
                    // Calculate new expiry timestamp: creation time + expiryDays
                    LocalDateTime newExpiryDate = link.getCreatedTime().toLocalDateTime().plusDays(expiryDays);
                    link.setExpiryTimeStamp(Timestamp.valueOf(newExpiryDate));
                    link.setStatus(R2PPaymentLink.Status.EXPIRED);
                    // Save the updated link
                    r2PRepository.saveAndFlush(link);
                    // generate notifications
                    sendPaymentLinkExpiryNotificationToLinkCreator(link);
                    log.info("Expired link ID: {} with new expiry timestamp: {}", link.getId(), link.getExpiryTimeStamp());
                });
            }
            log.info("Payment link expiration process completed successfully for {} Link", pendingLinks.size());
            return responseDTOBuilder.build(SUCCESS_CODE, "Expire payment link job Executed and " + pendingLinks.size() + " Links are Marked expired");
        } catch (Exception e) {
            log.error("Error in expiration job: {}", ExceptionUtils.getRootCauseMessage(e));
            return responseDTOBuilder.build(EXCEPTION_CODE);
        }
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

            CustomerProfile customerRequesteeProfile = getCustomerProfile(paymentModel.get().getRequesteeId());

            log.info("customerRequesteeProfile : {} ", customerRequesteeProfile);

            CustomerProfile customerRequesterProfile = getCustomerProfile(paymentModel.get().getRequesterId());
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
                    .createdTime(paymentModel.get().getCreatedTime())
                    .isActive(paymentModel.get().getIsActive()).isFavourite(paymentModel.get().getIsFavourite())
                    .requesterId(customerRequesterProfile.getCustomerId())
                    .requesterName(customerRequesterProfile.getFirstName() + " " + customerRequesterProfile.getLastName())
                    .requesterMobile(customerRequesterProfile.getMobile())
                    .requesteeId(customerRequesteeProfile.getCustomerId())
                    .requesteeName(customerRequesteeProfile.getFirstName() + " " + customerRequesteeProfile.getLastName())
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
        List<R2PPaymentLink> r2PPaymentLinkList = r2PRepository.findActiveLinksByRequesteeAndRequesterId(customerId);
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
                CustomerProfile receiverCustomerProfile = getCustomerProfile(customerId);
                CustomerProfile senderCustomerProfile = getCustomerProfile(r2PPaymentLink.getRequesteeId());
                R2PPaymentLinkDTO r2PPaymentLinkDTO = R2PPaymentLinkDTO.builder()
                        .id(r2PPaymentLink.getId())
                        .requesteeMobile(senderCustomerProfile.getMobile())
                        .requesteeId(senderCustomerProfile.getCustomerId())
                        .requesteeName(senderCustomerProfile.getFirstName() + " " + senderCustomerProfile.getLastName())
                        .requesterName(receiverCustomerProfile.getFirstName() + " " + receiverCustomerProfile.getLastName())
                        .requesterId(receiverCustomerProfile.getCustomerId())
                        .requesterMobile(receiverCustomerProfile.getMobile())
                        .deepLink(deepLink)
                        .status(r2PPaymentLink.getStatus().name())
                        .paymentLinkTypeIdentifier(paymentLinkTypeIdentifier)
                        .paymentUniqueCode(r2PPaymentLink.getPaymentUniqueCode())
                        .createdTime(r2PPaymentLink.getCreatedTime())
                        .updatedTime(r2PPaymentLink.getUpdateTimeStamp())
                        .expiryTimeStamp(r2PPaymentLink.getExpiryTimeStamp())
                        .requestText(requestText)
                        .amount(r2PPaymentLink.getAmount())
                        .param1(r2PPaymentLink.getParam1()) // param1 contains fileIds of uploaded attachments
                        .param2(r2PPaymentLink.getParam2()) // param2 contains txnId. for the case of paid and partial paid only
                        .transactionStatus(r2PPaymentLink.getTransactionStatus())
                        .requesterRemarks(r2PPaymentLink.getRequesterRemarks())
                        .requesteeRemarks(r2PPaymentLink.getRequesteeRemarks())
                        .build();
                r2PPaymentLinkDTOList.add(r2PPaymentLinkDTO);
            }
        }
        log.info("r2PPaymentLinkListDto   : {} ", r2PPaymentLinkDTOList);
        return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLinkDTOList);
    }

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
        final String logPrefix = "PaymentLinkFilter";
        try {
            Long loggedInCustomerId = getCustomerIdFromHeader(request);
            logStartProcess(logPrefix, loggedInCustomerId, filterRequest);

            List<R2PPaymentLink> baseRecords = r2PRepository.findActiveLinksByRequesteeAndRequesterId(loggedInCustomerId);
            log.info("{} Found {} base records for customer", logPrefix, baseRecords.size());

            List<R2PPaymentLink> filteredLinks = applyFilters(baseRecords, filterRequest, loggedInCustomerId, logPrefix);
            log.info("{} Filtering complete. {} records remaining", logPrefix, filteredLinks.size());
            logFilteredIds(filteredLinks, logPrefix);

//            filteredLinks.stream().forEach(pl -> {
//                if (pl.getTransactionStatus().equalsIgnoreCase(PENDING.name())) {
//                    if (pl.getParam2() != null && !pl.getParam2().isEmpty()) {
//                        R2PRequestDto r2PRequestDto = new R2PRequestDto();
//                        r2PRequestDto.setTxnId(pl.getParam2());
//                        //fetch Current status of the transaction from mw-payment-core table
//                        ResponseDTO transactionByIDFromPayment = mwPaymentRepository.getTransactionByIDFromPayment(r2PRequestDto);
//                        pl.setTransactionStatus(transactionByIDFromPayment.getTransactionStatus());
//                        r2PRepository.saveAndFlush(pl);
//                    }else{
//                        log.warn("Transaction Status is pending but we don't have any TransactionID saved in R2P table, payment Link : {}", pl);
//                    }
//                }
//            });


            List<R2PPaymentLinkDTO> dtoList = convertToDTOs(filteredLinks, loggedInCustomerId, logPrefix);

            return responseDTOBuilder.build(SUCCESS_CODE, dtoList);
        } catch (NumberFormatException e) {
            log.error("{} for Customer Id {} Invalid start date and end date format: {} - {}", logPrefix,
                    request.getHeader(ApplicationConstants.CUSTOMER_ID), filterRequest.getStartDate(),
                    filterRequest.getEndDate());
            return responseDTOBuilder.build(EXCEPTION_CODE, "Invalid start date and end date format");
        } catch (Exception e) {
            log.error("{} Unexpected error processing request for customer {}: {}", logPrefix, null, e.getMessage(), e);
            return responseDTOBuilder.build(EXCEPTION_CODE);
        }
    }

    @Override
    public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {


        try {
            log.info("Request {} Customer Profile {} SearchMasterDataObject {}", request, profile, masterData);
            Long loggedInCustomerId = getCustomerIdFromHeader(request);
            log.info("Logged in customer ID from header: {} searchCustomer id {}", loggedInCustomerId, profile.getCustomerId());
            R2PRequestLinkInfo r2PRequestLinkInfo = new R2PRequestLinkInfo();
            Optional<R2PPaymentLink> pendingRequestForLoggedInCustomer = r2PRepository.findFirstByRequesteeIdAndStatusOrderByCreatedTimeDesc(
                    loggedInCustomerId,
                    R2PPaymentLink.Status.PENDING
            );
            log.info("Pending request for logged in customer as a REQUESTEE: {}", pendingRequestForLoggedInCustomer);
            if (pendingRequestForLoggedInCustomer.isPresent()) {
                r2PRequestLinkInfo.setPaymentUniqueCode(pendingRequestForLoggedInCustomer.get().getPaymentUniqueCode());
                r2PRequestLinkInfo.setPendingPaymentLink(true);
                r2PRequestLinkInfo.setTransactionType(String.valueOf(REQUEST_MONEY));
            } else {
                r2PRequestLinkInfo.setPendingPaymentLink(false);
            }
            log.info("Pending r2PRequestLinkInfo for R2P bell icon on home Screen : {}", r2PRequestLinkInfo);
            if (UserType.CUSTOMER.equals(profile.getUserType())) {
                CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
                        .getCustomerMasterDataObject(masterData);
                customerSearchMasterDataObject.setR2PRequestLinkInfo(r2PRequestLinkInfo);
                log.info("Customer search master data object: {}", customerSearchMasterDataObject);
            }
        } catch (Exception e) {
            log.error("Error while fetching Pending r2PRequestLinkInfo  for R2P bell icon on home Screen for CustomerId :: {}. Error :: {}", profile.getCustomerId(),
                    e.getMessage());
        }

    }

    @Override
    public ResponseDTO getPaymentLinksByPaymentUniqueCode(HttpServletRequest request, R2PRequestLinkInfo r2PRequestLinkInfo) {


        log.info("Incoming Request {}", request);
        Long loggedInCustomerId = getCustomerIdFromHeader(request);
        log.info("Logged in customer ID - {} Payment Code - {}", loggedInCustomerId, r2PRequestLinkInfo.getPaymentUniqueCode());
        R2PPaymentLink r2PPaymentLink = r2PRepository.findByPaymentUniqueCodeAndIsActive(r2PRequestLinkInfo.getPaymentUniqueCode(), true);
        log.info("R2P Payment Link : {}", r2PPaymentLink);
        if (r2PPaymentLink == null) {
            log.warn("No active R2P payment link found for code: {}", r2PRequestLinkInfo.getPaymentUniqueCode());
            return responseDTOBuilder.build(NO_DATA_FOUND_CODE, NO_DATA_FOUND);
        }
        R2PPaymentLinkDTO r2PPaymentLinkDTO = addRequesterAndRequesteeMissingFieldsForPaymentLink(loggedInCustomerId, REQUEST_MONEY.name(), r2PPaymentLink);
        log.info("R2P Payment Link DTO : {}", r2PPaymentLinkDTO);
        return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLinkDTO);
    }

    @Override
    public ResponseDTO findPaymentLinksByTransactionID(String transactionId) {
        log.info("TransactionID : {} ", transactionId);
        Optional<R2PPaymentLink> r2PPaymentLink = r2PRepository.findFistByParam2TransactionID(transactionId);
        if (r2PPaymentLink.isPresent()) {
            log.info("R2P payment from DB : {} ", r2PPaymentLink.get());
            return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLink.get());
        }
        return responseDTOBuilder.build(NO_DATA_FOUND_CODE, NO_DATA_FOUND);
    }

    @Override
    public ResponseDTO findPaymentLinksByRequestId(Long requestId) {
        log.info("requestId : {} ", requestId);
        Optional<R2PPaymentLink> r2PPaymentLink = r2PRepository.findFirstByRequestId(requestId);
        if (r2PPaymentLink.isPresent()) {
            log.info("R2P payment from DB findPaymentLinksByRequestId: {} ", r2PPaymentLink.get());
            return responseDTOBuilder.build(SUCCESS_CODE, r2PPaymentLink.get());
        }
        return responseDTOBuilder.build(NO_DATA_FOUND_CODE, NO_DATA_FOUND);
    }

    private Long getCustomerIdFromHeader(HttpServletRequest request) {
        return Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID));
    }

    private void logStartProcess(String logPrefix, Long customerId, PaymentLinkFilterRequest filterRequest) {
        log.info("{} Starting filtering process for customer: {}", logPrefix, customerId);
        log.info("{} Raw filter request: {}", logPrefix, filterRequest.toString());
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
    }

    private List<R2PPaymentLink> applyFilters(List<R2PPaymentLink> links, PaymentLinkFilterRequest filterRequest, Long customerId, String logPrefix) {
        return links.stream()
                .filter(link -> {
                    boolean statusMatch = matchesStatus(link, filterRequest);
                    if (!statusMatch) {
                        log.info("{} Filtered out ID {} due to status mismatch", logPrefix, link.getId());
                    }
                    return statusMatch;
                })
                .filter(link -> {
                    boolean requestTypeMatch = matchesRequestType(link, customerId, filterRequest);
                    if (!requestTypeMatch) {
                        log.info("{} Filtered out ID {} due to request type mismatch", logPrefix, link.getId());
                    }
                    return requestTypeMatch;
                })
                .filter(link -> {
                    boolean dateMatch = matchesDateRange(link, filterRequest);
                    if (!dateMatch) {
                        log.info("{} Filtered out ID {} due to date range mismatch", logPrefix, link.getId());
                    }
                    return dateMatch;
                })
                .collect(Collectors.toList());
    }

    private void logFilteredIds(List<R2PPaymentLink> links, String logPrefix) {
        List<Long> ids = links.stream().map(R2PPaymentLink::getId).collect(Collectors.toList());
        log.info("{} Filtered IDs: {}", logPrefix, ids);
    }

    private List<R2PPaymentLinkDTO> convertToDTOs(List<R2PPaymentLink> links, Long loggedInCustomerId, String logPrefix) {
        List<R2PPaymentLinkDTO> r2PPaymentLinkDTOS = new ArrayList<>();
        if (links.isEmpty()) {
            log.info("{} No records available after filtering", logPrefix);
            return r2PPaymentLinkDTOS;
        }
        log.info("{} Starting DTO conversion for {} records", logPrefix, links.size());
        for (R2PPaymentLink link : links) {
            R2PPaymentLinkDTO dto = addRequesterAndRequesteeMissingFieldsForPaymentLink(loggedInCustomerId, logPrefix, link);
            r2PPaymentLinkDTOS.add(dto);
        }
        log.info("{} Successfully converted {} Payment links to DTOs", logPrefix, r2PPaymentLinkDTOS.size());
        return r2PPaymentLinkDTOS;
    }


    private R2PPaymentLinkDTO addRequesterAndRequesteeMissingFieldsForPaymentLink(Long loggedInCustomerId, String logPrefix, R2PPaymentLink link) {
        log.info("{} Processing payment link ID: {}", logPrefix, link.getId());
        // Determine payment link type and corresponding request text
        String paymentLinkTypeIdentifier = "To Receive";
        String requestText = REQUEST_SENT;
        if (loggedInCustomerId.equals(link.getRequesteeId())) {
            paymentLinkTypeIdentifier = "To Pay";
            requestText = REQUEST_RECEIVED;
            log.info("{} ID {} classified as 'To Pay'", logPrefix, link.getId());
        } else {
            log.info("{} ID {} classified as 'To Receive'", logPrefix, link.getId());
        }

        log.info("{} Looking up customer profiles for ID {}", logPrefix, link.getId());


        CustomerProfile requesterProfile = getCustomerProfile(link.getRequesterId());
        CustomerProfile requesteeProfile = getCustomerProfile(link.getRequesteeId());

        if (requesterProfile == null || requesteeProfile == null) {
            log.warn("{} Missing customer profile for ID {}. Receiver exists: {}, Sender exists: {}",
                    logPrefix, link.getId(), requesterProfile != null, requesteeProfile != null);
        }

        R2PPaymentLinkDTO dto = R2PPaymentLinkDTO.builder()
                .id(link.getId())
                .requesterId(requesterProfile.getCustomerId())
                .requesterName(requesterProfile.getFirstName() + " " + requesterProfile.getLastName())
                .requesterMobile(requesterProfile.getMobile())
                .requesteeId(requesteeProfile.getCustomerId())
                .requesteeName(requesteeProfile.getFirstName() + " " + requesteeProfile.getLastName())
                .requesteeMobile(requesteeProfile.getMobile())
                .deepLink(deepLink)
                .status(link.getStatus().name())
                .paymentLinkTypeIdentifier(paymentLinkTypeIdentifier)
                .requestText(requestText)
                .paymentUniqueCode(link.getPaymentUniqueCode())
                .createdTime(link.getCreatedTime())
                .updatedTime(link.getUpdateTimeStamp())
                .expiryTimeStamp(link.getExpiryTimeStamp())
                .amount(link.getAmount())
                .param1(link.getParam1())
                .param2(link.getParam2())
                .transactionStatus(link.getTransactionStatus())
                .requesterRemarks(link.getRequesterRemarks())
                .requesteeRemarks(link.getRequesteeRemarks())
                .build();

        log.info("{} Created DTO for ID {}: {}", logPrefix, link.getId(), dto);
        return dto;
    }

    private boolean matchesStatus(R2PPaymentLink link, PaymentLinkFilterRequest filter) {
        if (!filter.hasStatusFilter()) return true;
        return filter.getStatus().equalsIgnoreCase(link.getStatus().name());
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
        boolean match = isRequestSent ? customerId.equals(link.getRequesterId()) : customerId.equals(link.getRequesteeId());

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

            log.info("Date filter check - Link ID: {}, Created: {}, Start: {}, End: {}", link.getId(), created, startDate, endDate);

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

    private void sendPaymentLinkNotificationToLinkCreatorAndPayer(HttpServletRequest request, R2PPaymentLinkDTO paymentLinkDTO) {


        Long linkCreatorCustomerIdFromHeader = Long.valueOf(request.getHeader(ApplicationConstants.CUSTOMER_ID)); //the Person who ceates the link (SENDER)
        log.info("linkCreatorCustomerIdFromHeader : {} ", linkCreatorCustomerIdFromHeader);
        CustomerProfile linkCreatorCustomerProfile = getCustomerProfile(linkCreatorCustomerIdFromHeader);
        log.info("linkCreatorCustomerProfile profile : {} ", linkCreatorCustomerProfile);

        // fetch payer Profile
        CustomerProfile payerProfile = getCustomerProfileByMobileNo(paymentLinkDTO.getRequesteeMobile());
        log.info("payerProfile profile : {} ", payerProfile);

        sendNotificationToLinkCreatorDuringLinkCreation(request, paymentLinkDTO, payerProfile,linkCreatorCustomerProfile);

        sendNotificationToPayerDuringLinkCreation(request, paymentLinkDTO, payerProfile, linkCreatorCustomerProfile);
    }

    private CustomerProfile getCustomerProfile(Long customerID) {
        return customerProfileRepository
                .findByCustomerIdAndUserTypeAndUserSubType(customerID, UserType.CUSTOMER, UserSubType.SELF);
    }

    private CustomerProfile getCustomerProfileByMobileNo(String mobileNo) {
        return customerProfileRepository
                .findFirstByMobileAndUserTypeAndUserSubType(mobileNo, UserType.CUSTOMER, UserSubType.SELF);
    }

    private void sendNotificationToLinkCreatorDuringLinkCreation(HttpServletRequest request, R2PPaymentLinkDTO paymentLinkDTO, CustomerProfile payerProfile, CustomerProfile linkCreatorCustomerProfile) {

        String linkCreationDateTime = DateUtility.getTimefromTimestamp(new Timestamp(System.currentTimeMillis()),
                DD_MM_YYYY_HH_MM_SS_AA);
        // For Payer
        Map<String, Object> payerMap = new HashMap<>();
        payerMap.put(EngagementConstants.FIRST_NAME, payerProfile.getFullName());
        payerMap.put(EngagementConstants.RECEIVER_NAME, linkCreatorCustomerProfile.getFirstName() + " " + linkCreatorCustomerProfile.getLastName());
        payerMap.put(EngagementConstants.DATE_TIME, linkCreationDateTime);
        payerMap.put(EngagementConstants.BRAND_NAME, "iPay");
        payerMap.put(EngagementConstants.RECEIVER_NUMBER, linkCreatorCustomerProfile.getMobile());
        payerMap.put(EngagementConstants.TRANSACTION_REFERENCE_ID, Utility.getRequestId(request));
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE, customerCareHelp);
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE_SMS, smscustomerCareHelp);
        payerMap.put(EngagementConstants.APP_LINK, paymentLinkDTO.getDeepLink());
        payerMap.put(EngagementConstants.AMOUNT, String.valueOf(paymentLinkDTO.getAmount()));

        QueueDTO queueDTO = QueueDTO.builder().customerId(linkCreatorCustomerProfile.getCustomerId())
                .lang(linkCreatorCustomerProfile.getAppLanguage()).requestId(Utility.getRequestId(request))
                .notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap).build();
        log.info("Queue dto before pushing the notifications  - notification method()   : {} ", queueDTO);


        // send email, sms and In-App notification to link creator
        queueDTO.setCodeConstant(EngagementConstants.REQUEST_MONEY_PAYMENT_LINK_REQUESTER);
        producer.sendEmailAndSmsToTopic(queueDTO);
        log.info("email and sms notifications are sent to the Link Creator");

        queueDTO.setActionType(R2P_PAYMENT);

        producer.sendInAppNotificationToTopic(queueDTO);
        log.info("in-app notifications are sent to the Link Creator");
    }

    /**
     * this method is used to send notifications to the Payer who send money
     *
     * @param request
     * @param paymentLinkDTO
     * @param payerProfile
     * @param linkCreatorCustomerProfile
     */
    private void sendNotificationToPayerDuringLinkCreation(HttpServletRequest request, R2PPaymentLinkDTO paymentLinkDTO, CustomerProfile payerProfile, CustomerProfile linkCreatorCustomerProfile) {

        String linkCreationDateTime = DateUtility.getTimefromTimestamp(new Timestamp(System.currentTimeMillis()),
                DD_MM_YYYY_HH_MM_SS_AA);
        // For Payer
        Map<String, Object> payerMap = new HashMap<>();
        payerMap.put(EngagementConstants.FIRST_NAME, payerProfile.getFullName());
        payerMap.put(EngagementConstants.RECEIVER_NAME, linkCreatorCustomerProfile.getFullName());
        payerMap.put(EngagementConstants.DATE_TIME, linkCreationDateTime);
        payerMap.put(EngagementConstants.BRAND_NAME, "iPay");
        payerMap.put(EngagementConstants.RECEIVER_NUMBER, linkCreatorCustomerProfile.getMobile());
        payerMap.put(EngagementConstants.TRANSACTION_REFERENCE_ID, Utility.getRequestId(request));
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE, customerCareHelp);
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE_SMS, smscustomerCareHelp);
        payerMap.put(EngagementConstants.APP_LINK, paymentLinkDTO.getDeepLink());
        payerMap.put(EngagementConstants.AMOUNT, String.valueOf(paymentLinkDTO.getAmount()));

        // sending paymentlink creation notification to the Payer
        QueueDTO queueDTO = QueueDTO.builder().customerId(payerProfile.getCustomerId())
                .lang(payerProfile.getAppLanguage()).requestId(Utility.getRequestId(request))
                .notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap).build();
        log.info("Queue dto before pushing the notifications  - notification method()   : {} ", queueDTO);

        // send email, sms and in-app notification to payer
        queueDTO.setCodeConstant(EngagementConstants.REQUEST_MONEY_PAYMENT_LINK_REQUESTEE);
        producer.sendEmailAndSmsToTopic(queueDTO);
        log.info("email and sms notifications are sent are sent to the Payer");

        queueDTO.setActionType(R2P_PAYMENT); //action type to identify the type of notification for routing

        producer.sendInAppNotificationToTopic(queueDTO);
        log.info("In-App notifications are sent to the Payer");
    }

    private void sendPaymentLinkRejectNotificationToLinkCreator(R2PRequestDto r2PRequestDto) {

        R2PPaymentLink r2PPaymentLink = r2PRepository.findByPaymentUniqueCodeAndIsActive(r2PRequestDto.getPaymentUniqueCode(), true);
        log.info("paymentLink : {} ", r2PPaymentLink);

        // Link Creator
        CustomerProfile linkCreatorCustomerProfile = getCustomerProfile(r2PPaymentLink.getRequesterId());
        log.info("Link creator profile : {} ", linkCreatorCustomerProfile);

        // Payer profile
        CustomerProfile payerCustomerProfile = getCustomerProfile(r2PPaymentLink.getRequesteeId());
        log.info("Payer profile : {} ", payerCustomerProfile);

        sendRejectionNotificationToLinkCreator(r2PPaymentLink, linkCreatorCustomerProfile, payerCustomerProfile);
    }

    private void sendRejectionNotificationToLinkCreator(R2PPaymentLink paymentLink, CustomerProfile linkCreatorCustomerProfile, CustomerProfile payerCustomerProfile) {

        String linkCreationDateTime = DateUtility.getTimefromTimestamp(new Timestamp(System.currentTimeMillis()),
                DD_MM_YYYY_HH_MM_SS_AA);
        //for LinkCreator
        Map<String, Object> payerMap = new HashMap<>();
        payerMap.put(EngagementConstants.FIRST_NAME, payerCustomerProfile.getFullName());
        payerMap.put(EngagementConstants.RECEIVER_NAME, linkCreatorCustomerProfile.getFullName());
        payerMap.put(EngagementConstants.DATE_TIME, linkCreationDateTime);
        payerMap.put(EngagementConstants.BRAND_NAME, "iPay");
        payerMap.put(EngagementConstants.RECEIVER_NUMBER, linkCreatorCustomerProfile.getMobile());
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE, customerCareHelp);
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE_SMS, smscustomerCareHelp);
        payerMap.put(EngagementConstants.APP_LINK, paymentLink.getDeepLink());
        payerMap.put(EngagementConstants.AMOUNT, String.valueOf(paymentLink.getAmount()));

        // sending payment link in notification to link creator
        QueueDTO queueDTO = QueueDTO.builder().customerId(linkCreatorCustomerProfile.getCustomerId())
                .lang(linkCreatorCustomerProfile.getAppLanguage()).requestId(System.currentTimeMillis())
                .notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap).build();
        log.info("Queue dto before pushing the notifications : {} ", queueDTO);

        // send email, sms and in-app notification to LinkCreator
        queueDTO.setCodeConstant(REQUEST_MONEY_PAYMENT_LINK_REJECTED);
        producer.sendEmailAndSmsToTopic(queueDTO);
        log.info("emial and sms are sent to the Link Creator");

        queueDTO.setActionType(R2P_PAYMENT);
        producer.sendInAppNotificationToTopic(queueDTO);
        log.info("in app notifications are sent to the Link Creator");
    }

    public void sendPaymentLinkExpiryNotificationToLinkCreator(R2PPaymentLink paymentLink) {

        CustomerProfile linkCreatorCustomerProfile = getCustomerProfile(paymentLink.getRequesterId());
        log.info("Link creator profile : {} ", linkCreatorCustomerProfile);

        /// we might use this to send expiry notification to the Payer as well in future
        CustomerProfile payerProfile = getCustomerProfile(paymentLink.getRequesteeId());
        log.info("Payer profile profile : {} ", payerProfile);

        sendNotificationToLinkCreatorDuringLinkExpiry(paymentLink, linkCreatorCustomerProfile, payerProfile);
    }

    private void sendNotificationToLinkCreatorDuringLinkExpiry(R2PPaymentLink paymentLink, CustomerProfile linkCreatorCustomerProfile, CustomerProfile payerProfile) {

        String linkCreationDateTime = DateUtility.getTimefromTimestamp(new Timestamp(System.currentTimeMillis()),
                DD_MM_YYYY_HH_MM_SS_AA);
        // LinkCreator
        Map<String, Object> payerMap = new HashMap<>();
        payerMap.put(EngagementConstants.FIRST_NAME, payerProfile.getFullName());
        payerMap.put(EngagementConstants.RECEIVER_NAME, linkCreatorCustomerProfile.getFullName());
        payerMap.put(EngagementConstants.DATE_TIME, linkCreationDateTime);
        payerMap.put(EngagementConstants.BRAND_NAME, "iPay");
        payerMap.put(EngagementConstants.RECEIVER_NUMBER, linkCreatorCustomerProfile.getMobile());
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE, customerCareHelp);
        payerMap.put(EngagementConstants.CALL_CENTRE_HELPLINE_SMS, smscustomerCareHelp);
        payerMap.put(EngagementConstants.APP_LINK, paymentLink.getDeepLink());
        payerMap.put(EngagementConstants.AMOUNT, String.valueOf(paymentLink.getAmount()));

        // sending payment link notifications to LinkCreator
        QueueDTO queueDTO = QueueDTO.builder().customerId(linkCreatorCustomerProfile.getCustomerId())
                .lang(linkCreatorCustomerProfile.getAppLanguage()).requestId(System.currentTimeMillis())
                .notificationChannel(NotificationChannels.EMAIL).additionalFields(payerMap).build();
        log.info("Queue dto before pushing the notifications  {} ", queueDTO);


        // send email, sms and in-app notification Link Creator
        queueDTO.setCodeConstant(EngagementConstants.REQUEST_MONEY_PAYMENT_LINK_EXPIRY);
        producer.sendEmailAndSmsToTopic(queueDTO);
        log.info("email and sms notifications are sent to Link Creator");
        queueDTO.setActionType(R2P_PAYMENT);
        producer.sendInAppNotificationToTopic(queueDTO);
        log.info("in app notifications are sent to the Link Creator");
    }

}
