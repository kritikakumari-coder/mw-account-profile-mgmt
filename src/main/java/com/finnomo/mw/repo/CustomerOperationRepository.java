package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest;
import com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse;
import com.finnomo.mw.grpc.config.CustomerOperationRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.CustomerOperationRepositoryServiceGrpc.CustomerOperationRepositoryServiceBlockingStub;
import com.finnomo.mw.model.CustomerOperationLogging;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Slf4j
@Component
public class CustomerOperationRepository{

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;
	
	public CustomerOperationLogging saveAndFlush(CustomerOperationLogging data) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			CustomerOperationRepositoryServiceBlockingStub stub = CustomerOperationRepositoryServiceGrpc
					.newBlockingStub(channel);

			CustomerOperationResponse grpcResponse = stub.saveAndFlush(
					CustomerOperationRequest.newBuilder().setRequestDTO(mapper.writeValueAsString(data)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), CustomerOperationLogging.class);
		} catch (Exception e) {
			log.error("Error occured while saving customer logging data : {}", data.getCustomerId());
			return null;
		}
	}
}
