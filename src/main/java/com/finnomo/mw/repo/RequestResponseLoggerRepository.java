package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.RequestResponseLoggerRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.RequestResponseLoggerRepositoryServiceGrpc.RequestResponseLoggerRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.RequestResponseLoggerRepositoryServiceOuterClass.RequestResponseLoggerRequest;
import com.finnomo.mw.grpc.config.RequestResponseLoggerRepositoryServiceOuterClass.RequestResponseLoggerResponse;
import com.finnomo.mw.model.RequestResponseLogger;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author biswa.sahoo
 *
 */

@Slf4j
@Component
public class RequestResponseLoggerRepository{
	
	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;
	
	public RequestResponseLogger save(RequestResponseLogger data) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			RequestResponseLoggerRepositoryServiceBlockingStub stub = RequestResponseLoggerRepositoryServiceGrpc
					.newBlockingStub(channel);

			RequestResponseLoggerResponse grpcResponse = stub.save(
					RequestResponseLoggerRequest.newBuilder().setRequestDTO(mapper.writeValueAsString(data)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getLoggerResponse(), RequestResponseLogger.class);
		} catch (Exception e) {
			log.error("Error occured while saving request response data");
			return null;
		}
	}
}
