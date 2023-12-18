package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.DeletePaymentLinkDTO;
import com.finnomo.mw.dto.FetchTxnHistoryDTO;
import com.finnomo.mw.dto.GetPaymentLinksDTO;
import com.finnomo.mw.dto.GetTransactionRQDTO;
import com.finnomo.mw.dto.MerchantPaymentLinkDTO;
import com.finnomo.mw.dto.MerchantPaymentLinkResponseDAO;
import com.finnomo.mw.dto.MerchantPaymentLinkTransactionDAO;
import com.finnomo.mw.dto.MerchantRQDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.dto.UpdatePaymentLinkFavouriteRQDTO;
import com.finnomo.mw.dto.UserTypeDetailsForVelocity;
import com.finnomo.mw.dto.UserValidationDto;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionStatus;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.MerchantPaymentLinkRepository;
import com.finnomo.mw.repo.ThirdPartyRequestResponseRepository;
import com.finnomo.mw.repo.TransactionHistoryRepository;
import com.finnomo.mw.util.AmountUtility;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.MerchantPaymentLinkUtil;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.VelocityServiceUtility;
import com.finnomo.mw.util.WalletEncryption;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class MerchantPaymentLinkServiceImpl implements MerchantPaymentLinkService {

	@Value("${merchant.firebase.key}")
	private String firebaseKey;

	@Value("${merchant.link.comment.validator}")
	private String commentRegex;

	@Value("${merchant.payment.link.size}")
	private int listLinkSize;

	@Value("${merchant.domain.uri.prefix}")
	private String uriPrefix;

	@Value("${merchant.payment.link}")
	private String paymentLink;

	@Autowired
	@Qualifier(ApplicationConstants.MPL_REST_TEMPLATE)
	private RestTemplate restTemplate;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	MerchantPaymentLinkRepository merchantpaymentLinkrepo;

	@Autowired
	ThirdPartyRequestResponseRepository thirdPartyLogger;

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Autowired
	private VelocityServiceUtility velocityService;

	@Autowired
	private TransactionHistoryRepository transactionHistoryRepository;
	
	@Autowired
	private MerchantPaymentLinkUtil merchantPaymentLinkUtil;

	@Override
	public ResponseEntity<Object> createPaymentLink(String api, HttpServletRequest request, MerchantRQDTO paymentDTO) {
		Long customerId = null;
		Long agentId = null;
		ResponseDTO responseDTO = null;
		Long requestId = 0L;
		Double parsedAmount = 0D;
		String reqJson = paymentDTO.toString();
		try {
			requestId = Utility.getRequestId(request);
			agentId = Utility.getAgentId(request);
			log.info("create merchant payment link Request id : {}, agentId : {}", requestId, agentId);
			AgentDetail agentDetail = agentDetailRepository.findByAgentId(agentId);
			if (agentDetail == null) {
				log.info("Agent data is not available for agent ID : {}", agentId);
				return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.INVALID_AGENT_CODE),
						HttpStatus.OK);
			}
			customerId = agentDetail.getCustomerId();

			MerchantPaymentLinkDTO paymentModel = new MerchantPaymentLinkDTO();
			List<MerchantPaymentLinkDTO> linkSize = merchantpaymentLinkrepo
					.findAllByAgentIdAndIsActiveOrderByUpdatedTimeDesc(agentId, true);
			if (linkSize != null && linkSize.size() > listLinkSize) {
				log.info("Agent id : {} exceeded maximum number of active pament links", agentId);
				responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE, "Exceeded active payment link limit");
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}

			paymentModel.setRequestBody(reqJson);

			CustomerProfile customerProfile = customerProfileRepository.findByCustomerId(customerId);

			if (customerProfile == null) {
				return new ResponseEntity<>(
						responseDTOBuilder.build(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE),
						HttpStatus.OK);
			}
			UserTypeDetailsForVelocity userTypeDetails = UserTypeDetailsForVelocity.builder()
					.userType(customerProfile.getUserType()).userSubType(customerProfile.getUserSubType()).build();			
			UserValidationDto userValidation = UserValidationDto.builder().identifier(customerProfile.getMobile())
					.userTypeDetails(userTypeDetails).build();
			responseDTO = velocityService.customerKycCheck(userValidation);

			if (responseDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}

			parsedAmount = AmountUtility.convertAmount(WalletEncryption.decrypt(paymentDTO.getAmount()));

			paymentModel.setAmount(parsedAmount);
			if (!StringUtils.isEmpty(paymentDTO.getComment()) && paymentDTO.getComment().trim().length() != 0
					&& paymentDTO.getComment().length() > 250) {
				paymentDTO.setComment(paymentDTO.getComment().substring(0, 249));
			}

			if (!Pattern.compile(commentRegex).matcher(paymentDTO.getComment()).matches()) {
				return new ResponseEntity<>(responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE),
						HttpStatus.OK);
			}
			String paymentCode = merchantPaymentLinkUtil.generatePaymentCode();
			while (merchantpaymentLinkrepo.findByPaymentUniqueCodeAndIsActive(paymentCode, true) != null)
				paymentCode = merchantPaymentLinkUtil.generatePaymentCode();

			String shortPaymentLink = merchantPaymentLinkUtil.generatePaymentLink(paymentCode, request);

			String urlUniqueCode = shortPaymentLink.replaceAll(uriPrefix + "/", "");

			StringBuilder originalUrl = new StringBuilder();
			originalUrl.append(paymentLink);
			originalUrl.append("s=" + paymentCode);

			paymentModel.setMerchantId(customerId);
			paymentModel.setAgentId(agentId);
			paymentModel.setCreatedTime(DateUtility.getCurrentTimeStamp());
			paymentModel.setUpdatedTime(DateUtility.getCurrentTimeStamp());
			paymentModel.setMerchantComment(paymentDTO.getComment());
			paymentModel.setRequestMethod(request.getMethod());
			paymentModel.setApiName(api);
			paymentModel.setIsActive(true);
			paymentModel.setIsFavourite(paymentDTO.getIsFavourite());
			paymentModel.setPaymentUniqueCode(paymentCode);
			paymentModel.setPaymentLink(originalUrl.toString());
			paymentModel.setShortPaymentLink(shortPaymentLink);
			paymentModel.setLinkUrlUniqueCode(urlUniqueCode);
			paymentModel.setExpired(false);
			merchantpaymentLinkrepo.save(paymentModel);

			MerchantPaymentLinkResponseDAO response = MerchantPaymentLinkResponseDAO.builder().merchantId(customerId)
					.requestedAmount(parsedAmount).paymentUniqueCode(paymentModel.getPaymentUniqueCode())
					.shortPaymentUrl(paymentModel.getShortPaymentLink())
					.creationTime(paymentModel.getCreatedTime().getTime()).comment(paymentModel.getMerchantComment())
					.agentId(agentId).paymentUrlUniqueCode(urlUniqueCode).paymentUrl(paymentModel.getPaymentLink())
					.isActive(paymentModel.getIsActive()).isFavourite(paymentModel.getIsFavourite()).build();
			log.info("Payment link successfully generated for agent id : {} for amount of : {}", agentId,
					paymentModel.getAmount());
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, response);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Generating dynamic payment link encountered errors: {}", api,
					requestId, null, e.getMessage());
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

	@Override
	public ResponseEntity<Object> fetchPreviousLinks(String api, HttpServletRequest request,
			GetPaymentLinksDTO getPaymentLinksDTO) {
		Long agentId = null;
		ResponseDTO responseDTO = null;
		Long requestId = null;
		try {
			List<MerchantPaymentLinkResponseDAO> response = new ArrayList<>();
			if (getPaymentLinksDTO.getCommentDesc() != null && !getPaymentLinksDTO.getCommentDesc().isEmpty()) {
				log.info("Searching previous payment link by comment : {}", getPaymentLinksDTO.getCommentDesc());
				response = fetchPaymentLinkByComment(api, request, getPaymentLinksDTO);
				if (ObjectUtils.isEmpty(response)) {
					responseDTO = responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					return new ResponseEntity<>(responseDTO, HttpStatus.OK);
				}
				responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, response);
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}
			requestId = Utility.getRequestId(request);
			agentId = Utility.getAgentId(request);
			List<MerchantPaymentLinkDTO> paymentModel = merchantpaymentLinkrepo
					.findAllByAgentIdAndIsActiveAndExpiredOrderByIsFavouriteDescUpdatedTimeDesc(agentId, true, false);
			response.addAll(getPaymentLinkList(paymentModel));
			log.info("List of existing payment codes have been successfully generated for agent id : {}", agentId);
			List<MerchantPaymentLinkResponseDAO> sortedList = response.stream()
				    .sorted(Comparator.comparing(MerchantPaymentLinkResponseDAO::getCreationTime).reversed())
				    .collect(Collectors.toList());
			sortedList = sortedList.stream()
				    .sorted(Comparator.comparing(MerchantPaymentLinkResponseDAO::getIsFavourite, Comparator.reverseOrder())
				        .thenComparing(MerchantPaymentLinkResponseDAO::getCreationTime, Comparator.reverseOrder()))
				    .collect(Collectors.toList());

			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, sortedList);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Generating DynamicQRCode encountered errors: {}", api,
					requestId, null, e.getMessage());
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

	@Override
	public ResponseEntity<Object> deletePaymentLinks(String api, HttpServletRequest request,
			DeletePaymentLinkDTO paymentDTO) {
		Long requestId = null;
		try {
			requestId = Utility.getRequestId(request);
			Long agentId = Utility.getAgentId(request);
			log.info("Deleting payment link for agent id : {}", agentId);
			MerchantPaymentLinkDTO merchantPaymentLinkDTO = merchantpaymentLinkrepo
					.findByAgentIdAndPaymentUniqueCode(agentId, paymentDTO.getPaymentCode());
			merchantPaymentLinkDTO.setIsActive(false);
			merchantpaymentLinkrepo.save(merchantPaymentLinkDTO);
			log.info("Successfully deleted payment link for agent id {} with payment code : {}", agentId,
					paymentDTO.getPaymentCode());
			ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " Generating DynamicQRCode encountered errors: {}", api,
					requestId, null, e.getMessage());
			ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

	@Override
	public MerchantPaymentLinkResponseDAO createLinkObject(MerchantPaymentLinkDTO favPaymentLinks) {
		return MerchantPaymentLinkResponseDAO.builder().agentId(favPaymentLinks.getAgentId())
				.merchantId(favPaymentLinks.getMerchantId()).comment(favPaymentLinks.getMerchantComment())
				.creationTime(favPaymentLinks.getCreatedTime().getTime()).requestedAmount(favPaymentLinks.getAmount())
				.shortPaymentUrl(favPaymentLinks.getShortPaymentLink())
				.paymentUniqueCode(favPaymentLinks.getPaymentUniqueCode()).isFavourite(favPaymentLinks.getIsFavourite())
				.isActive(favPaymentLinks.getIsActive()).build();
	}

	@Override
	public List<MerchantPaymentLinkResponseDAO> getPaymentLinkList(List<MerchantPaymentLinkDTO> paymentModel) {
		List<MerchantPaymentLinkResponseDAO> response = new ArrayList<>();
		for (MerchantPaymentLinkDTO prevPaymentLinks : paymentModel) {
			MerchantPaymentLinkResponseDAO favouriteLinkDAO = createLinkObject(prevPaymentLinks);
			response.add(favouriteLinkDAO);
		}
		return response;
	}

	@Override
	public ResponseEntity<Object> getPaymentLinkTransactionHistory(String api, HttpServletRequest request,
			GetTransactionRQDTO paymentDTO) {
		Long requestId = 0L;
		ResponseDTO responseDTO = null;
		try {
			requestId = Utility.getRequestId(request);
			log.info("Getting list of payment link transactions for payment code : {}", paymentDTO.getPaymentCode());
			List<MerchantPaymentLinkTransactionDAO> transactionList = new ArrayList<>();
			FetchTxnHistoryDTO txnObj = new FetchTxnHistoryDTO();
			txnObj.setTxnStatus(TransactionStatus.SUCCESS);
			txnObj.setAction(TransactionAction.CREDIT);
			List<TransactionHistoryDTO> txnHistory = transactionHistoryRepository
					.findAllByMerchantPaymentCodeAndTransactionStatusAndTransactionActionOrderByTransactionDateTimeDesc(
							paymentDTO, txnObj.getTxnStatus(), txnObj.getAction());
			if (txnHistory == null) {
				log.info("No transaction history found for payment code : {}", paymentDTO.getPaymentCode());
				return new ResponseEntity<>(ResponseCodeConstant.NO_DATA_FOUND_CODE, HttpStatus.OK);
			}
			MerchantPaymentLinkDTO paymentModel = merchantpaymentLinkrepo
					.findByPaymentUniqueCodeAndIsActive(paymentDTO.getPaymentCode(), true);
			for (TransactionHistoryDTO listTxn : txnHistory) {
				MerchantPaymentLinkTransactionDAO txn = MerchantPaymentLinkTransactionDAO.builder()
						.customerName(listTxn.getPayerName()).customerPhone(listTxn.getPayerMobileNo())
						.creationDate(listTxn.getTransactionDateTime().getTime()).amount(listTxn.getTransactionAmount())
						.paymentShortLink(paymentModel.getShortPaymentLink()).agentId(paymentModel.getAgentId())
						.paymentUniqueCode(paymentDTO.getPaymentCode()).transactionId(listTxn.getTransactionId())
						.build();
				transactionList.add(txn);
			}
			log.info("Request id : {}, Successfully generated list of transactions made for payment code : {}", requestId,
 					paymentDTO.getPaymentCode());
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, transactionList);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		} catch (Exception e) {
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

	@Override
	public List<MerchantPaymentLinkResponseDAO> fetchPaymentLinkByComment(String api, HttpServletRequest request,
			GetPaymentLinksDTO paymentDTO) {
		List<MerchantPaymentLinkResponseDAO> response = new ArrayList<>();
		try {
			Long agentId = Utility.getAgentId(request);
			log.info("Seaching comment based on keyword : {} for agent id : {}", paymentDTO.getCommentDesc(), agentId);
			List<MerchantPaymentLinkDTO> paymentModelList = merchantpaymentLinkrepo
					.findByAgentIdAndIsActiveAndMerchantCommentNotNull(agentId, true, paymentDTO.getCommentDesc());
			if(paymentModelList.isEmpty()) {
				log.error(ResponseConstant.NO_DATA_FOUND_MSG);
				return response;
			}
			log.info("Found {} matching comments for agent id {}", paymentDTO.getCommentDesc(), agentId);
			for (MerchantPaymentLinkDTO paymentList : paymentModelList) {
				MerchantPaymentLinkResponseDAO link = MerchantPaymentLinkResponseDAO.builder()
						.agentId(paymentList.getAgentId()).comment(paymentList.getMerchantComment())
						.isActive(paymentList.getIsActive()).isFavourite(paymentList.getIsFavourite())
						.merchantId(paymentList.getMerchantId()).creationTime(paymentList.getCreatedTime().getTime())
						.paymentUniqueCode(paymentList.getPaymentUniqueCode())
						.shortPaymentUrl(paymentList.getShortPaymentLink()).requestedAmount(paymentList.getAmount())
						.paymentUrl(paymentList.getPaymentLink()).build();
				response.add(link);
			}
			if (response.isEmpty()) {
				log.info("No data found for comment {} for agent Id {}", paymentDTO.getCommentDesc(), agentId);
				response = null;
			}
		} catch (Exception e) {
			log.info("Error while searching payment link by comment : {}", e.getMessage());
		}
		return response;
	}

	@Override
	public ResponseEntity<Object> updateMerchantPaymentLinkFavourite(String api, HttpServletRequest request,
			UpdatePaymentLinkFavouriteRQDTO paymentDTO) {
		try {
			Long agentId = Utility.getAgentId(request);
			String paymentCode = paymentDTO.getPaymentCode();
			log.info("Setting is favourite to : {} for agent id : {} and payment code : {}",
					paymentDTO.getIsFavourite(), agentId, paymentDTO.getPaymentCode());
			MerchantPaymentLinkDTO paymentDetails = merchantpaymentLinkrepo
					.findByPaymentUniqueCodeAndIsActive(paymentCode, true);
			if (paymentDetails != null && paymentDTO.getIsFavourite() != null) {
				paymentDetails.setIsFavourite(paymentDTO.getIsFavourite());
				merchantpaymentLinkrepo.save(paymentDetails);
				log.info("Is favourite has been set to : {} for agent id : {} and payment code : {}",
						paymentDTO.getIsFavourite(), agentId, paymentDTO.getPaymentCode());
				ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			} else {
				log.info("Invalid request for request id : {}", Utility.getRequestId(request));
				ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("Error while updating is favourite payment code , error : {}", e.getMessage());
			ResponseDTO responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

	
	@Override
	public ResponseEntity<Object> decodePaymentCode(String api, HttpServletRequest request, String paymentCode) {
		Long requestId = 0L;
		ResponseDTO responseDTO = null;
		try {
			requestId = Utility.getRequestId(request);
			log.info("Checking payment code : {} for request id : {}",paymentCode, requestId);
			MerchantPaymentLinkDTO paymentModel = merchantpaymentLinkrepo.findByPaymentUniqueCodeAndIsActiveAndIsExpired(paymentCode,true,false);
			if(paymentModel == null) {
				log.info("No data available for payment code : {}",paymentCode);
				responseDTO = responseDTOBuilder.build(ResponseCodeConstant.INVALID_PAYMENT_LINK);
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}
			CustomerProfile merchantProfile = customerProfileRepository.findByCustomerId(paymentModel.getMerchantId());
			if(ObjectUtils.isEmpty(merchantProfile)) {
				log.info("No merchant profile found");
				responseDTO = responseDTOBuilder.build(ResponseCodeConstant.PROFILE_DOES_NOT_EXIST_CODE);
				return new ResponseEntity<>(responseDTO, HttpStatus.OK);
			}
			MerchantPaymentLinkResponseDAO response = MerchantPaymentLinkResponseDAO.builder()
					.merchantId(paymentModel.getMerchantId()).requestedAmount(paymentModel.getAmount())
					.paymentUniqueCode(paymentModel.getPaymentUniqueCode())
					.shortPaymentUrl(paymentModel.getShortPaymentLink())
					.creationTime(paymentModel.getCreatedTime().getTime()).comment(paymentModel.getMerchantComment())
					.isActive(paymentModel.getIsActive()).isFavourite(paymentModel.getIsFavourite())
					.agentId(paymentModel.getAgentId()).paymentUrlUniqueCode(paymentModel.getLinkUrlUniqueCode())
					.paymentUrl(paymentModel.getPaymentLink()).merchantName(merchantProfile.getFirstName())
					.merchantMobile(merchantProfile.getMobile()).serviceNumber(merchantProfile.getServiceNumber())
					.build();
			log.info("Successfully decoded payment code : {} ", paymentCode);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, response);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
		catch (Exception e) {
			log.error("error while decoding payment code : {}", paymentCode);
			responseDTO = responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);
			return new ResponseEntity<>(responseDTO, HttpStatus.OK);
		}
	}

}
