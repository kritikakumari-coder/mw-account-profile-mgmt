package com.finnomo.mw.util;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.grpc.config.ImageServiceGrpc;
import com.finnomo.mw.grpc.config.ImageServiceGrpc.ImageServiceBlockingStub;
import com.finnomo.mw.grpc.config.ImageServiceOuterClass.ImageRequest;
import com.finnomo.mw.grpc.config.ImageServiceOuterClass.ImageResponse;
import com.finnomo.mw.model.JourneyCustomerIdMapping;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ImageUtility {

	@Value("${mw.file.url}")
	private String url;

	@Value("${file.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;

	public ResponseDTO getImageData(String userId, ImageDTO image) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			ImageServiceBlockingStub stub = ImageServiceGrpc.newBlockingStub(channel);

			ImageResponse grpcResponse = stub.getImageData
					(ImageRequest.newBuilder().setUserId(userId).setRequestDTO(mapper.writeValueAsString(image)).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), ResponseDTO.class);
		} catch (Exception e) {
			log.error("Error occured while fetching image with id : {}", image.getImageId());
			return null;
		}
	}
}
