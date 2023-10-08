package com.finnomo.mw.grpc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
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
			log.info("Inside findByUserTypeAndUserSubTypeAndKycType for kycLimitMaster.");
			KycLimitMaster kycLimitMaster = null;
			List<KycLimitMaster> kycList = kycLimitMasterRepo.findAll();
			for (KycLimitMaster limitMaster : kycList) {

				KycLimitEmbeddable kycLimitId = limitMaster.getId();

				if (request.getKycType().equals(kycLimitId.getKycType().name())
						&& request.getUserType().equals(kycLimitId.getUserType().name())
						&& request.getUserSubType().equals(kycLimitId.getUserSubType().name())) {
					kycLimitMaster = limitMaster;
					break;
				}

			}
			if (kycLimitMaster == null) {
				response.setStatus(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				responseObserver.onNext(response.build());
				responseObserver.onCompleted();
			}
			log.info("KycLimitMaster data found is : {}", kycLimitMaster);
			String jsonString = mapper.writeValueAsString(kycLimitMaster);
			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			response.setResponseDTO(jsonString);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error(
					"Error occured while fetching kyc limit details for user type : {}, user sub type : {} and kyc type : {}",
					request.getUserType(), request.getUserSubType(), request.getKycType());
			log.error("Error e : {}", e.getMessage());
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}
}