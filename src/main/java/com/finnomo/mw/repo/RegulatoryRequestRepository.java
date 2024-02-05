package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.grpc.config.RegulatoryRequestRepository.RegulatoryResponse;
import com.finnomo.mw.grpc.config.RegulatoryRequestRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.RegulatoryRequestRepositoryServiceGrpc.RegulatoryRequestRepositoryServiceBlockingStub;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RegulatoryRequestRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;
	
	public RegulatoryRequest findFirstByCustomerIdAndAction(Long customerId, ActionType registration) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			RegulatoryRequestRepositoryServiceBlockingStub stub = RegulatoryRequestRepositoryServiceGrpc
					.newBlockingStub(channel);

			RegulatoryResponse grpcResponse = stub.findFirstByCustomerIdAndAction(
					com.finnomo.mw.grpc.config.RegulatoryRequestRepository.RegulatoryRequest.newBuilder()
							.setCustomerId(String.valueOf(customerId)).setAction(registration.name()).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getRegulatoryRequest(), RegulatoryRequest.class);
		} catch (Exception e) {
			log.error("Error occured while fetching notification device registration for device id : {}", customerId);
			return null;
		}
	}

	public List<RegulatoryRequest> findAllByRfiFlag(Boolean rfiFlag) {
		log.info("flag",rfiFlag);
		List<RegulatoryRequest> response = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			RegulatoryRequestRepositoryServiceBlockingStub stub = RegulatoryRequestRepositoryServiceGrpc
					.newBlockingStub(channel);

			RegulatoryResponse grpcResponse = stub
					.findAllByRfiFlag(com.finnomo.mw.grpc.config.RegulatoryRequestRepository.RegulatoryRequest
							.newBuilder().setRfiFlag(rfiFlag).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			int resultSize = grpcResponse.getRegulatoryRequestListCount();
			for (int i = 0; i < resultSize; i++) {
				response.add(mapper.readValue(grpcResponse.getRegulatoryRequestList(i), RegulatoryRequest.class));
			}
			return response;
		} catch (Exception e) {
			log.error("Error occured while fetching notification device registration for device id");
			return response;
		}
	}

	public RegulatoryRequest saveAndFlush(RegulatoryRequest mwRegulatoryRequest) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			RegulatoryRequestRepositoryServiceBlockingStub stub = RegulatoryRequestRepositoryServiceGrpc
					.newBlockingStub(channel);

			RegulatoryResponse grpcResponse = stub
					.saveAndFlush(com.finnomo.mw.grpc.config.RegulatoryRequestRepository.RegulatoryRequest.newBuilder()
							.setRequestDto(mapper.writeValueAsString(mwRegulatoryRequest)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getRegulatoryRequest(), RegulatoryRequest.class);
		} catch (Exception e) {
			log.error("Error occured while fetching notification device registration for customer id : {}",
					mwRegulatoryRequest.getCustomerId());
			return null;
		}
	}

}
