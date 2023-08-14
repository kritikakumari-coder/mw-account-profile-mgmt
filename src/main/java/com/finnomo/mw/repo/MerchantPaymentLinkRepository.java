package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.util.DefaultUriBuilderFactory;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.MerchantPaymentLinkDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MerchantPaymentLinkRepository {
	
	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private Builder webClientBuilder;
	
	@Value("${core.profile.url}")
	private String coreProfileBaseUrl;
	
	private static final String URL = CoreAPIConstants.MERCHANT_PAYMENT_LINK;
	private static final Class<MerchantPaymentLinkDTO> CLASS = MerchantPaymentLinkDTO.class;
	private static final String AGENT_ID = "agentId";
	private static final String IS_ACTIVE = "isActive";
	private static final String CREATED_TIME = "createdTime";
	private static final String PAYMENT_UNIQUE_CODE = "paymentUniqueCode";
	private static final String EXPIRED = "expired";
	public static final String IS_FAVOURITE = "isFavourite";
	private static final String MERCHANT_COMMENT = "merchantComment";
	
	public MerchantPaymentLinkDTO save(MerchantPaymentLinkDTO merchantPaymentLinkDTO) {
		log.info("Saving merchant payment link for",merchantPaymentLinkDTO.getAgentId());
		return webClient.saveCore(URL, merchantPaymentLinkDTO, CLASS);
	}

	public List<MerchantPaymentLinkDTO> findAllByAgentIdAndIsActiveOrderByUpdatedTimeDesc(Long agentId, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(AGENT_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				Utility.getSortParam(CREATED_TIME, Direction.DESC));

		return webClient.getInstances(responseDto, MerchantPaymentLinkDTO.class);
	}

	public MerchantPaymentLinkDTO findByPaymentUniqueCodeAndIsActive(String paymentCode, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(PAYMENT_UNIQUE_CODE, paymentCode, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				null);

		return webClient.getFirstInstance(responseDto, MerchantPaymentLinkDTO.class);
	}

	public List<MerchantPaymentLinkDTO> findAllByAgentIdAndIsActiveAndExpiredOrderByIsFavouriteDescUpdatedTimeDesc(
			Long agentId, boolean isActive, boolean expired) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(AGENT_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.MATCH),
				new SearchCriteria(EXPIRED, expired, SearchOperation.MATCH));
		
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				Utility.getSortParam(IS_FAVOURITE, Direction.DESC));
		List<MerchantPaymentLinkDTO> previousLinks = webClient.getInstances(responseDto, MerchantPaymentLinkDTO.class);
		List<MerchantPaymentLinkDTO> isFavouriteList = previousLinks.stream()
                .filter(MerchantPaymentLinkDTO::getIsFavourite)
                .collect(Collectors.toList());

        List<MerchantPaymentLinkDTO> notFavouriteList = previousLinks.stream()
                .filter(obj -> !obj.getIsFavourite())
                .collect(Collectors.toList());
        
        previousLinks = new ArrayList<>();
        previousLinks.addAll(isFavouriteList);
        previousLinks.addAll(notFavouriteList);
		return previousLinks;
	}

	public MerchantPaymentLinkDTO findByAgentIdAndPaymentUniqueCode(Long agentId, @NotNull String paymentCode) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(PAYMENT_UNIQUE_CODE, paymentCode, SearchOperation.EQUAL),
				new SearchCriteria(AGENT_ID, agentId, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				null);

		return webClient.getFirstInstance(responseDto, MerchantPaymentLinkDTO.class);
	}

	public List<MerchantPaymentLinkDTO> findByAgentIdAndIsActiveAndMerchantCommentNotNull(Long agentId, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(AGENT_ID, agentId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.MATCH),
				new SearchCriteria(MERCHANT_COMMENT, isActive, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				Utility.getSortParam(CREATED_TIME, Direction.DESC));

		return webClient.getInstances(responseDto, MerchantPaymentLinkDTO.class);
	}

	public ResponseDTO saveAll(List<MerchantPaymentLinkDTO> dctList) {
		ResponseDTO response = new ResponseDTO();
		try {
		log.info("Saving merchant payment link list");
		webClientBuilder.build().patch().uri(new DefaultUriBuilderFactory(coreProfileBaseUrl).builder().path(URL).build()).bodyValue(dctList).retrieve()
				.bodyToMono(ResponseDTO.class).block();
		response.setStatusCode(ResponseCodeConstant.SUCCESS_CODE);
		return response;
		}
		catch(Exception e) {
			log.error("Error while saving list : {}",e.getMessage());
			return null;
		}
	}

	public List<MerchantPaymentLinkDTO> findOldLinks(Date parse, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(CREATED_TIME, parse, SearchOperation.LESS_THAN_EQUAL),
				new SearchCriteria(IS_ACTIVE, isActive, SearchOperation.MATCH));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(URL, criterias,
				null);

		return webClient.getInstances(responseDto, MerchantPaymentLinkDTO.class);
	}

}
