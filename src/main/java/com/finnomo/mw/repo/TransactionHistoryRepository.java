package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
import com.finnomo.mw.util.HeadersConsumer;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TransactionHistoryRepository {

	@Value("${core.internal.payment.url}")
	private String coreInternalPaymentUrl;

	@Autowired
	private Builder webClientBuilder;

	@Autowired
	private WebClientUtility webClientUtility;

	private static final String TRANSACTION_HISTORY_BY_PAYMENTCODE = "/txnHistoryByMerchantPaymentCode";

	public List<TransactionHistoryDTO> findAllByMerchantPaymentCodeAndTransactionStatusAndTransactionActionOrderByTransactionDateTimeDesc(
			GetTransactionRQDTO paymentCode, TransactionStatus txnStatus, TransactionAction action) {
		List<TransactionHistoryDTO> transaction = new ArrayList<>();
		try {
			log.info("Checking transaction history for payment link : {}", paymentCode.getPaymentCode());
			HeadersConsumer headersConsumer = new HeadersConsumer();
			UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreInternalPaymentUrl).builder()
					.path(TRANSACTION_HISTORY_BY_PAYMENTCODE);
			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uriBuilder.build()).bodyValue(paymentCode).headers(headersConsumer)
					.retrieve().bodyToMono(ResponseDTO.class).block();
			if (responseDTO != null) {
				log.info("transaction history response from core for payment link : {} is {}",
						paymentCode.getPaymentCode(), responseDTO.getStatusCode());
				transaction = webClientUtility.getInstances(responseDTO, TransactionHistoryDTO.class);
				
				return  transaction.stream()
			            .filter(obj -> obj.getTransactionStatus() == txnStatus && obj.getTransactionAction() == action)
			            .collect(Collectors.toList());
			}
			return transaction;
		} catch (Exception e) {
			log.error("Error while fetching transaction history for payment code : {} is : {}",
					paymentCode.getPaymentCode(), e.getMessage());
			return transaction;
		}
	}

}
