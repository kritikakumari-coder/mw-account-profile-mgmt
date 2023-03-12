package com.finnomo.mw.service;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.RegulatoryRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

	@Value("${mw.onboard.base.url}")
	String mwOnboardURI;
	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	WebClient.Builder webClientBuilder;

	@Autowired
	private RegulatoryService regulatoryService;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO deregisterAtQcb(String api, Long requestId, CustomerProfile profile, ModuleName moduleName) {
		RegulatoryRequest qcbRegistrationRequestDetails = regulatoryService
				.getQcbRegistrationRequestDetails(profile.getCustomerId());
		if (qcbRegistrationRequestDetails != null
				&& qcbRegistrationRequestDetails.getStatus().equals(ThirdPartyStatus.SUCCESS)) {
			RegulatoryRequestDTO qcbDetails = regulatoryService.recordQcbRequestDetails(requestId, moduleName.name(),
					ActionType.DE_REGISTRATION, profile.getCustomerId(), null, null);
			RegulatoryRequest regulatoryRequest = convertToModel(qcbDetails);
			regulatoryService.saveQcbRequestDetails(regulatoryRequest);
			log.info(ApplicationConstants.LOG_PREFIX + "QcbRequestDetails for deleting account at qcb: ", api,
					requestId, profile.getCustomerId(), qcbDetails);
			ResponseDTO response = webClientBuilder.build().post()
					.uri(mwOnboardURI.concat(CoreAPIConstants.DEREGISTER_QCB)).bodyValue(qcbDetails).retrieve()
					.bodyToMono(ResponseDTO.class).block();
			if (response != null && (response.getStatusCode() == ResponseCodeConstant.PENDING_CODE)) {
				response.setStatusCode(ResponseCodeConstant.SUCCESS_CODE);
			}
			return response;
		} else {
			log.info(ApplicationConstants.LOG_PREFIX, " Not registered on QCB so skipping QCB", api, requestId,
					profile.getCustomerId());
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
	}

	private RegulatoryRequest convertToModel(RegulatoryRequestDTO dto) {
		return modelMapper.map(dto, RegulatoryRequest.class);
	}

}
