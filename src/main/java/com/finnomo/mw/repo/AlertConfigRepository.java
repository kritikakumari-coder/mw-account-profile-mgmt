/**
 * 
 */
package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.CustomerOperationRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest;
import com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse;
import com.finnomo.mw.grpc.config.AlertConfigRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.AlertConfigRepositoryServiceGrpc.AlertConfigRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest;
import com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse;
import com.finnomo.mw.grpc.config.CustomerOperationRepositoryServiceGrpc.CustomerOperationRepositoryServiceBlockingStub;
import com.finnomo.mw.model.AlertConfig;
import com.finnomo.mw.model.CustomerOperationLogging;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Component
public class AlertConfigRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;

	public AlertConfig findByWalletId(Long walletId) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.build();

			AlertConfigRepositoryServiceBlockingStub stub = AlertConfigRepositoryServiceGrpc.newBlockingStub(channel);

			AlertConfigResponse grpcResponse = stub.findByWalletId(
					AlertConfigRequest.newBuilder().setWalletId(mapper.writeValueAsString(walletId)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), AlertConfig.class);
		} catch (Exception e) {
			log.error("Error occured while saving customer logging data : {}", walletId);
			return null;
		}
	}
	
	public AlertConfig saveAndFlush(AlertConfig requestDTO) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.build();

			AlertConfigRepositoryServiceBlockingStub stub = AlertConfigRepositoryServiceGrpc.newBlockingStub(channel);

			AlertConfigResponse grpcResponse = stub.saveAndFlush(
					AlertConfigRequest.newBuilder().setRequestDTO(mapper.writeValueAsString(requestDTO)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), AlertConfig.class);
		} catch (Exception e) {
			log.error("Error occured while saving customer logging data : {}", requestDTO);
			return null;
		}
	}


}
