package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.grpc.config.LockingGridRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.LockingGridRepositoryServiceGrpc.LockingGridRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.LockingGridService.LockingGridRequest;
import com.finnomo.mw.grpc.config.LockingGridService.LockingGridResponse;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

/**
 * @author biswa.sahoo
 */

@Slf4j
@Component
public class LockingGridRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;

	public List<LockingGrid> findAllByCustomerIdOrderByCreationTimestampDesc(Long customerId) {
		List<LockingGrid> response = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub.findAllByCustomerIdOrderByCreationTimestampDesc(
					LockingGridRequest.newBuilder().setCustomerId(customerId).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			int resultSize = grpcResponse.getResponseDTOListCount();
			for (int i = 0; i < resultSize; i++) {
				response.add(mapper.readValue(grpcResponse.getResponseDTOList(i), LockingGrid.class));
			}
			return response;
		} catch (Exception e) {
			log.error("Error occured while fetching locking grid data for customer id : {}", customerId);
			return response;
		}
	}

	public List<LockingGrid> findAllByCustomerIdAndLockEventType(Long customerId,
			LockEventType lockEventFromUnockEvent) {
		List<LockingGrid> response = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub.findAllByCustomerIdOrderByCreationTimestampDesc(
					LockingGridRequest.newBuilder().setCustomerId(customerId)
							.setLockEventFromUnockEvent(lockEventFromUnockEvent.name()).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			int resultSize = grpcResponse.getResponseDTOListCount();
			for (int i = 0; i < resultSize; i++) {
				response.add(mapper.readValue(grpcResponse.getResponseDTOList(i), LockingGrid.class));
			}
			return response.stream().filter(lockGrid -> lockGrid.getLockEventType().equals(lockEventFromUnockEvent)).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Error occured while fetching locking grid data for customer id : {}", customerId);
			return response;
		}
	}

	public String deleteAll(List<LockingGrid> lockGrids) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();
			LockingGridRequest.Builder request = LockingGridRequest.newBuilder();
			for (LockingGrid reqResLog : lockGrids) {
				request.addRequestDTOList(mapper.writeValueAsString(reqResLog));
			}
			
			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc
					.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub.deleteAll(request.build());
			
			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			if(grpcResponse.getStatus() >= ResponseCodeConstant.SUCCESS_CODE) {
				return ResponseConstant.SUCCESS_STATUS;
			}
			return ResponseConstant.FAILURE_STATUS;
		} catch (Exception e) {
			log.error("Error occured while saving request response data");
			return ResponseConstant.ERROR_MSG;
		}
	}

	public LockingGrid saveAndFlush(LockingGrid data) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc
					.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub.saveAndFlush(
					LockingGridRequest.newBuilder().setRequestDTO(mapper.writeValueAsString(data)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), LockingGrid.class);
		} catch (Exception e) {
			log.error("Error occured while saving request response data");
			return null;
		}
	}

	public LockingGrid findFirstByCustomerId(Long customerId) {

		LockingGrid response = new LockingGrid();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub
					.findFirstByCustomerId(LockingGridRequest.newBuilder().setCustomerId(customerId).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());

			response = mapper.readValue(grpcResponse.getResponseDTO() , LockingGrid.class);
			return response;
		} catch (Exception e) {
			log.error("Error occured while fetching first locking grid data for customer id : {}", customerId);
			return response;
		}
	}
}