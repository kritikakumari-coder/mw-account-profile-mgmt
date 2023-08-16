package com.finnomo.mw.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.util.DefaultUriBuilderFactory;
import org.springframework.web.util.UriBuilder;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UserValidationDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class VelocityServiceUtility {

	@Value("${core.velocity.url}")
	private String coreVelocityUrl;

	@Autowired
	private Builder webClientBuilder;

	private static final String KYC_CHECK = "/user/validation";

	public ResponseDTO customerKycCheck(UserValidationDto userValidation) {
		try {
			log.info("Checking kyc status for customer mobile : {}", userValidation.getIdentifier());
			UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreVelocityUrl).builder().path(KYC_CHECK);
			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uriBuilder.build()).bodyValue(userValidation)
					.retrieve().bodyToMono(ResponseDTO.class).block();
			if (responseDTO != null) {
				log.info("KYC response from core for customer mobile : {} is {}", userValidation.getIdentifier(),
						responseDTO.getStatusCode());
				return responseDTO;
			}
			return null;
		} catch (Exception e) {
			log.error("Error while validating user with mobile : {} is : {}", userValidation.getIdentifier(),
					e.getMessage());
			return null;
		}
	}

}
