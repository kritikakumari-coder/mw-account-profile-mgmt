package com.finnomo.mw.grpc.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.grpc.config.KycLimitMasterRepositoryServiceGrpc.KycLimitMasterRepositoryServiceImplBase;
import com.finnomo.mw.grpc.config.KycLimitMasterRepositoryServiceOuterClass.KycLimitMasterRequest;
import com.finnomo.mw.grpc.config.KycLimitMasterRepositoryServiceOuterClass.KycLimitMasterResponse;
import com.finnomo.mw.model.KycLimitEmbeddable;
import com.finnomo.mw.model.KycLimitMaster;
import com.finnomo.mw.repo.KycLimitMasterRepository;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class KycLimitMasterConfigController extends KycLimitMasterRepositoryServiceImplBase {

	@Autowired
	private KycLimitMasterRepository kycLimitMasterRepo;

	@Override
	public void findByUserTypeAndUserSubTypeAndKycType(KycLimitMasterRequest request,
			StreamObserver<KycLimitMasterResponse> responseObserver) {
		KycLimitMasterResponse.Builder response = KycLimitMasterResponse.newBuilder();
		ObjectMapper mapper = new ObjectMapper();
		try {
			KycLimitEmbeddable embeddableId = KycLimitEmbeddable.builder()
					.kycType(KycType.valueOf(request.getKycType())).userType(UserType.valueOf(request.getUserType()))
					.userSubType(UserSubType.valueOf(request.getUserSubType())).build();
			Optional<KycLimitMaster> kycOptional = kycLimitMasterRepo.findById(embeddableId);
			KycLimitMaster result = kycOptional.orElse(null);
			if (result == null) {
				response.setStatus(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				responseObserver.onNext(response.build());
				responseObserver.onCompleted();
			}
			String jsonString = mapper.writeValueAsString(result);
			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			response.setResponseDTO(jsonString);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error(
					"Error occured while fetching kyc limit details for user type : {}, user sub type : {} and kyc type : {}",
					request.getUserType(), request.getUserSubType(), request.getKycType());
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}
}