package com.finnomo.mw.grpc.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.enums.TicketStatus;
import com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest;
import com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse;
import com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfigServiceGrpc.OrgAccessFunctionalityConfigServiceImplBase;
import com.finnomo.mw.model.OrgAccessFunctionalityConfig;
import com.finnomo.mw.repo.OrgAccessFunctionalityConfigRepository;
import com.finnomo.mw.util.Utility;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OrgAccessFunctionalityConfigController extends OrgAccessFunctionalityConfigServiceImplBase {

	@Autowired
	private OrgAccessFunctionalityConfigRepository orgAccessFunctionalityConfigRepository;

	@Override
	public void findFirstByOrganizationCodeAndIsActiveAndTicketStatus(OrgAccessFunctionalityConfigRequest request,
			StreamObserver<OrgAccessFunctionalityConfigResponse> responseObserver) {
		OrgAccessFunctionalityConfigResponse.Builder response = OrgAccessFunctionalityConfigResponse.newBuilder();
		try {
			Optional<OrgAccessFunctionalityConfig> result = orgAccessFunctionalityConfigRepository
					.findFirstByOrganizationCodeAndIsActiveAndTicketStatus(Long.valueOf(request.getCustomerId()),
							request.getIsActive(), TicketStatus.valueOf(request.getTicketStatus()));
			if (!result.isPresent()) {
				response.setStatus(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				responseObserver.onNext(response.build());
				responseObserver.onCompleted();
				return;
			}

			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			response.setData(Utility.getString(result.get()));
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("Error occured for org code : {}", request.getCustomerId());
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}

}
