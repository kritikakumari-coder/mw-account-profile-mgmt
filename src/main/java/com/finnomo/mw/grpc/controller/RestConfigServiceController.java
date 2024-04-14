package com.finnomo.mw.grpc.controller;

import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.enums.BankServiceName;
import com.finnomo.mw.grpc.config.RestConfigServiceGrpc.RestConfigServiceImplBase;
import com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest;
import com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse;
import com.finnomo.mw.model.RestServiceConfig;
import com.finnomo.mw.repo.RestServiceConfigRepository;
import com.finnomo.mw.util.Utility;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RestConfigServiceController extends RestConfigServiceImplBase{

	@Autowired
	private RestServiceConfigRepository restConfigRepo;
	
	@Override
	public void findByServiceName(RestConfigRequest request, StreamObserver<RestConfigResponse> responseObserver) {
		RestConfigResponse.Builder response = RestConfigResponse.newBuilder();
		try {
			RestServiceConfig result = restConfigRepo
					.findByServiceName(
							BankServiceName.valueOf(request.getServiceName()));
			if (ObjectUtils.isEmpty(result)) {
				response.setStatus(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				responseObserver.onNext(response.build());
				responseObserver.onCompleted();
			}

			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			response.setResponseDTO(Utility.getString(result));
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("Error occured while searching for service name : {}", request.getServiceName());
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}

}
