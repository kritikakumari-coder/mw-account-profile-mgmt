package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ModuleDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.ModuleStepMaster;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class ModuleStepMasterRepository{
	
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;
	
	@Value("${core.common.url}")
	private String coreCommonBaseUrl;
	
	public ModuleStepMaster findFirstByUriIgnoreCase(String uri) {
		ModuleDTO moduleDTO = ModuleDTO.builder().uri(uri).build();

		ResponseDTO responseDTO = webClientBuilder.build().post().uri(coreCommonBaseUrl.concat(CoreAPIConstants.MODULE_DROPOWN)).bodyValue(moduleDTO).retrieve()
				.bodyToMono(ResponseDTO.class).block();
		return webClient.getFirstInstance(responseDTO, ModuleStepMaster.class);
	}

}
