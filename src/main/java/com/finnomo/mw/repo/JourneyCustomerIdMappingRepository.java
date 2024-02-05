package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepositoryServiceGrpc.JourneyCustomerIdMappingRepositoryServiceBlockingStub;
import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JourneyCustomerIdMappingRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;

	public JourneyCustomerIdMapping findByJourneyCode(String code) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			JourneyCustomerIdMappingRepositoryServiceBlockingStub stub = JourneyCustomerIdMappingRepositoryServiceGrpc
					.newBlockingStub(channel);

			JourneyCustomerIdMappingResponse grpcResponse = stub
					.findByJourneyCode(JourneyCustomerIdMappingRequest.newBuilder().setCode(code).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), JourneyCustomerIdMapping.class);
		} catch (Exception e) {
			log.error("Error occured while fetching journey code : {}", code);
			return null;
		}
	}

}
