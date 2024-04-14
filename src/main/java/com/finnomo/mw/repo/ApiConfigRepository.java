package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceGrpc.ApiConfigRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest;
import com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse;
import com.finnomo.mw.model.ApiConfig;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ApiConfigRepository{

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	
	@Autowired
	private Utility utility;
	
	public ApiConfig findByType(ActionType actionType) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			ApiConfigRepositoryServiceBlockingStub stub = ApiConfigRepositoryServiceGrpc.newBlockingStub(channel);

			ApiConfigResponse grpcResponse = stub.findByType(ApiConfigRequest.newBuilder()
					.setActionType(actionType.name()).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), ApiConfig.class);
		} catch (Exception e) {
			log.error(
					"Error occured while fetching api config data with agent type as : {}",
					actionType);
			return null;
		}
	}

}
