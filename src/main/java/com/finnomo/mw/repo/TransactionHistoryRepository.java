package com.finnomo.mw.repo;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.util.DefaultUriBuilderFactory;
import org.springframework.web.util.UriBuilder;

import com.finnomo.mw.dto.GetTransactionRQDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionHistoryDTO;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionStatus;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TransactionHistoryRepository {

	@Value("${core.internal.payment.url}")
	private String coreInternalPaymentUrl;

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private Builder webClientBuilder;

	private static final String MERCHANT_PAYMENT_LINK = "merchantPaymentCode";
	private static final String TRANSACTION_STATUS = "transactionStatus";
	private static final String TRANSACTION_ACTION = "transactionAction";
	private static final String TRANSACTION_HISTORY_BY_PAYMENTCODE = "/transaction-history/";
	public static final String TRANSACTION_DATE_TIME = "transactionDateTime";
	public static final String TRANSACTION_TYPE = "transactionType";
	public static final String CUSTOMER_ID = "customerId";

	public List<TransactionHistoryDTO> findAllByMerchantPaymentCodeAndTransactionStatusAndTransactionActionOrderByTransactionDateTimeDesc(
			GetTransactionRQDTO paymentCode, TransactionStatus txnStatus, TransactionAction action) {
		List<TransactionHistoryDTO> transaction = new ArrayList<>();
		try {
			UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreInternalPaymentUrl).builder()
					.path(TRANSACTION_HISTORY_BY_PAYMENTCODE);
			URI uri = uriBuilder.build();
			List<SearchCriteria> criterias = Arrays.asList(
					new SearchCriteria(MERCHANT_PAYMENT_LINK, paymentCode.getPaymentCode(), SearchOperation.EQUAL),
					new SearchCriteria(TRANSACTION_STATUS, txnStatus, SearchOperation.EQUAL),
					new SearchCriteria(TRANSACTION_ACTION, action, SearchOperation.EQUAL));

			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(criterias).retrieve()
					.bodyToMono(ResponseDTO.class).block();

			if (responseDTO != null) {
				log.info("transaction history response from core for payment link : {} is {}",
						paymentCode.getPaymentCode(), responseDTO.getStatusCode());
				transaction = webClient.getInstances(responseDTO, TransactionHistoryDTO.class);
				Collections.sort(transaction,
						Comparator.comparing(TransactionHistoryDTO::getTransactionDateTime).reversed());
				return transaction;
			}
			return transaction;
		} catch (Exception e) {
			log.error("Error while fetching transaction history for payment code : {} is : {}",
					paymentCode.getPaymentCode(), e.getMessage());
			return transaction;
		}
	}

	public TransactionHistoryDTO findFirstByCustomerIdOrderByTransactionDateTimeDesc(Long customerId) {
		List<TransactionHistoryDTO> transaction = new ArrayList<>();
		try {
			UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreInternalPaymentUrl).builder()
					.path(TRANSACTION_HISTORY_BY_PAYMENTCODE);
			URI uri = uriBuilder.build();
			List<SearchCriteria> criterias = Arrays
					.asList(new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL));

			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(criterias).retrieve()
					.bodyToMono(ResponseDTO.class).block();

			if (responseDTO != null) {
				log.info("transaction history response from core for customerId : {} is {}", customerId,
						responseDTO.getStatusCode());
				transaction = webClient.getInstances(responseDTO, TransactionHistoryDTO.class);
				Collections.sort(transaction,
						Comparator.comparing(TransactionHistoryDTO::getTransactionDateTime).reversed());
				if (!transaction.isEmpty())
					return transaction.get(0);
			}
			return null;
		} catch (Exception e) {
			log.error("Error while fetching transaction history for customerId : {} is : {}", customerId,
					e.getMessage());
			return null;
		}
	}

	public TransactionHistoryDTO findFirstByCustomerIdAndTransactionTypeOrderByTransactionDateTimeDesc(Long customerId,
			TransactionType transactionType) {
		List<TransactionHistoryDTO> transaction = new ArrayList<>();
		try {
			UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreInternalPaymentUrl).builder()
					.path(TRANSACTION_HISTORY_BY_PAYMENTCODE);
			URI uri = uriBuilder.build();
			List<SearchCriteria> criterias = Arrays.asList(
					new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
					new SearchCriteria(TRANSACTION_TYPE, transactionType, SearchOperation.EQUAL));

			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(criterias).retrieve()
					.bodyToMono(ResponseDTO.class).block();

			if (responseDTO != null) {
				log.info("transaction history response from core for customerId : {} is {}", customerId,
						responseDTO.getStatusCode());
				transaction = webClient.getInstances(responseDTO, TransactionHistoryDTO.class);
				Collections.sort(transaction,
						Comparator.comparing(TransactionHistoryDTO::getTransactionDateTime).reversed());
				if (!transaction.isEmpty())
					return transaction.get(0);
			}
			return null;
		} catch (Exception e) {
			log.error("Error while fetching transaction history for customerId : {} is : {}", customerId,
					e.getMessage());
			return null;
		}
	}

}
