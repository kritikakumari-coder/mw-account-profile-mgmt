package com.finnomo.mw.repo;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.JourneyCodeSearchDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepositoryServiceGrpc;
import com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepositoryServiceGrpc.JourneyCustomerIdMappingRepositoryServiceBlockingStub;
import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.util.CorrelationClientInterceptor;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JourneyCustomerIdMappingRepository {

	@Value("${mw.registration.url}")
	private String url;

	@Value("${registration.grpc.port}")
	private String port;
	@Autowired
	private Utility utility;
	@Autowired
	private WebClientUtility webClient;
	
	public static final String JOURNEY_CODE = "/journeyCode";

	public JourneyCustomerIdMapping findByJourneyCode(String code) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String correlationId = utility.getCorrelationIdForNextCall(url);
			ManagedChannel channel = ManagedChannelBuilder.forAddress(url, Integer.valueOf(port)).usePlaintext()
					.intercept(new CorrelationClientInterceptor(correlationId)).build();

			JourneyCustomerIdMappingRepositoryServiceBlockingStub stub = JourneyCustomerIdMappingRepositoryServiceGrpc
					.newBlockingStub(channel);

			JourneyCustomerIdMappingResponse grpcResponse = stub
					.findByJourneyCode(JourneyCustomerIdMappingRequest.newBuilder().setCode(code).build());

			channel.shutdown();
			log.info(LoggerConstants.GRPC_RESPONSE_STATUS, grpcResponse.getStatus());
			return mapper.readValue(grpcResponse.getResponseDTO(), JourneyCustomerIdMapping.class);
		} catch (Exception e) {
			log.error("Error occured while fetching journey code : {}", code);
			return null;
		}
	}
	
	public List<JourneyCustomerIdMapping> findByCustomerIds(HttpServletRequest request,List<Long> customerIds) {
		JourneyCodeSearchDTO dto = JourneyCodeSearchDTO.builder().customerIds(customerIds).build();
		try {
			ResponseDTO responseDTO = webClient.callMwViaPostAPI(MWBaseUrlType.ACC_REG, APIConstants.API_VERSIONING+JOURNEY_CODE, dto, webClient.getHeaders(request));
			log.info("response from acc-reg : {} ",responseDTO);
			return webClient.getInstances(responseDTO, JourneyCustomerIdMapping.class);
		} catch (Exception e) {
			log.error("Error occured while fetching journey code list : {}", e.getLocalizedMessage());
			return null;
		}
	}

}
