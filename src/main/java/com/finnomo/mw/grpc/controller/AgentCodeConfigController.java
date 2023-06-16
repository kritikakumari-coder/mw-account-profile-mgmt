package com.finnomo.mw.grpc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest;
import com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse;
import com.finnomo.mw.grpc.config.AgentCodeConfigRepositoryServiceGrpc.AgentCodeConfigRepositoryServiceImplBase;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.repo.AgentCodeConfigRepository;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentCodeConfigController extends AgentCodeConfigRepositoryServiceImplBase {

	@Autowired
	private AgentCodeConfigRepository agentCodeConfigRepo;

	@Override
	public void findByAgentType(AgentCodeConfigRequest request,
			StreamObserver<AgentCodeConfigResponse> responseObserver) {
		AgentCodeConfigResponse.Builder response = AgentCodeConfigResponse.newBuilder();
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<AgentCodeConfig> result = agentCodeConfigRepo
					.findByAgentType(AgentType.valueOf(request.getAgentType()));
			if (result.isEmpty()) {
				response.setStatus(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				responseObserver.onNext(response.build());
				responseObserver.onCompleted();
			}
			for (AgentCodeConfig regulatoryReq : result) {
				response.addResponseDTO(mapper.writeValueAsString(regulatoryReq));
			}
			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("Error occured for agent tye : {}", request.getAgentType());
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}

}
