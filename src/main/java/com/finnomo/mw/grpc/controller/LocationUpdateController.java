package com.finnomo.mw.grpc.controller;


import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.LocationUpdateDTO;
import com.finnomo.mw.grpc.config.LocationDetailsServiceGrpc.LocationDetailsServiceImplBase;
import com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest;
import com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse;
import com.finnomo.mw.service.UserBasedLocationUpdateService;
import com.finnomo.mw.service.impl.LocationUpdateFactory;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class LocationUpdateController extends LocationDetailsServiceImplBase{

	@Autowired
	private LocationUpdateFactory locationUpdateFactory;
	
	@Autowired
	private ObjectMapper mapper;
	
	@Override
	public void updateLocationDetails(LocationDetailsRequest request,
			StreamObserver<LocationDetailsResponse> responseObserver) {
		LocationDetailsResponse.Builder response = LocationDetailsResponse.newBuilder();
		try {
			LocationUpdateDTO locationDetails = mapper.readValue(request.getTerminalDetails(), LocationUpdateDTO.class);
			log.info("location dto values : {}", mapper.writeValueAsString(locationDetails));
			UserBasedLocationUpdateService locationService= locationUpdateFactory.getInstance(locationDetails.getUserType());
			locationService.updateLocation(locationDetails);
			response.setStatus(ResponseCodeConstant.SUCCESS_CODE);
			response.setMessage(ResponseConstant.SUCCESS);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("Error occured while updating location details : {}", ExceptionUtils.getStackTrace(e));
			response.setStatus(ResponseCodeConstant.EXCEPTION_CODE);
			responseObserver.onNext(response.build());
			responseObserver.onCompleted();
		}
	}

	public void updateLocationDetails(LocationUpdateDTO locationDTO) {
		try {
			log.info("location dto values : {}", mapper.writeValueAsString(locationDTO));
			UserBasedLocationUpdateService locationService = locationUpdateFactory
					.getInstance(locationDTO.getUserType());
			locationService.updateLocation(locationDTO);
		} catch (Exception e) {
			log.error("Exception while updating location details : {}", ExceptionUtils.getStackTrace(e));
		}
	}
	
}
