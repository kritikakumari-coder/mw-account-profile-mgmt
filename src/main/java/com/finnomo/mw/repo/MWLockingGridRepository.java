package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.LockingGridRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.LockingGridRepositoryServiceGrpc.LockingGridRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.LockingGridService.LockingGridRequest;
import com.finnomo.mw.grpc.config.LockingGridService.LockingGridResponse;
import com.finnomo.mw.model.MWLockingGrid;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MWLockingGridRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	
	@Autowired
	private Utility utility;
	
	public List<MWLockingGrid> findAllByCustomerId(Long customerId){
		List<MWLockingGrid> response = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc.newBlockingStub(channel);

			LockingGridResponse grpcResponse = stub
					.findAllByCustomerId(LockingGridRequest.newBuilder().setCustomerId(customerId).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			int resultSize = grpcResponse.getResponseDTOListCount();
			for (int i = 0; i < resultSize; i++) {
				response.add(mapper.readValue(grpcResponse.getResponseDTOList(i), MWLockingGrid.class));
			}
			return response;
		} catch (Exception e) {
			log.error("Error occured while fetching locking grid data for customer id : {}", customerId);
			return response;
		}
	}
	
	public void deleteAll(List<MWLockingGrid> lockGrid) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();
			
			LockingGridRequest.Builder request = LockingGridRequest.newBuilder();
			
			for (MWLockingGrid reqResLog : lockGrid) {
				request.addRequestDTOList(mapper.writeValueAsString(reqResLog));
			}
			
			LockingGridRepositoryServiceBlockingStub stub = LockingGridRepositoryServiceGrpc
					.newBlockingStub(channel);
			
			LockingGridResponse grpcResponse = stub.deleteAll(request.build());
			
			channel.shutdown();
			log.info(ApplicationConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
		} catch (Exception e) {
			log.error("unlockGrid Error:{}", e);
		}
	}
}
