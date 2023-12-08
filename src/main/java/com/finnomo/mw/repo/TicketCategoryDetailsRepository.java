package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TicketCategoryInfo;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class TicketCategoryDetailsRepository {
	
	@Value("${core.ticket.url}")
	private String coreTicketBaseUrl;
	
	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private WebClient.Builder webClientBuilder;
	

	public TicketCategoryInfo findByTicketCategory(String categoryId) {
		try {
			String url = UriComponentsBuilder.fromUriString(coreTicketBaseUrl+"Category/")
			        .path(categoryId)
			        .build().toUriString();


		ResponseDTO responseDTO = webClientBuilder.build().get().uri(url).retrieve()
				.bodyToMono(ResponseDTO.class).block();
		return webClient.getFirstInstance(responseDTO, TicketCategoryInfo.class);
		}
		catch(Exception e) {
			return null;
		}
	}

}
