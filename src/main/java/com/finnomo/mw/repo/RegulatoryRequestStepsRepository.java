package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceGrpc.RegulatoryRequestStepRepositoryServiceBlockingStub;
import com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest;
import com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse;
import com.finnomo.mw.model.RegulatoryRequestSteps;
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
public class RegulatoryRequestStepsRepository{

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;

	public RegulatoryRequestSteps saveAndFlush(RegulatoryRequestSteps qcbRequestStep) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			RegulatoryRequestStepRepositoryServiceBlockingStub stub = RegulatoryRequestStepRepositoryServiceGrpc
					.newBlockingStub(channel);

			RegulatoryRequestStepResponse grpcResponse = stub.saveAndFlush(RegulatoryRequestStepRequest.newBuilder()
					.setRequestDTO(mapper.writeValueAsString(qcbRequestStep)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), RegulatoryRequestSteps.class);
		} catch (Exception e) {
			log.error("Error occured while saving regulatory request step data.");
			return null;
		}
	}

}
