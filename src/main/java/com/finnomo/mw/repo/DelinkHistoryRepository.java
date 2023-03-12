package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.DelinkHistoryDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DelinkHistoryRepository {

	@Value("${core.onboard.base.url}")
	private String coreOnboardBaseUrl;

	@Autowired
	WebClient.Builder webClientBuilder;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private WebClientUtility webClientUtility;

	public DelinkHistoryDTO findFirstByNewMobileOrderByIdDesc(String mobile) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.NEW_MOBILE, mobile, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClientUtility.getDataFromCoreWithCriteria(CoreAPIConstants.DELINK_HISTORY,
				criterias, Utility.getSortParam(ApplicationConstants.ID, Direction.DESC));

		return webClientUtility.getFirstInstance(responseDto, DelinkHistoryDTO.class);

	}

	public ResponseDTO update(Map<String, Object> map, DelinkHistoryDTO delinkHistoryDTO) {

		if (map.isEmpty()) {
			log.info("No Delink History Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClientUtility.updateCore(CoreAPIConstants.DELINK_HISTORY + delinkHistoryDTO.getId(), map);

	}

	public ResponseDTO save(DelinkHistoryDTO delinkHistory) {

		return webClientBuilder.build().post().uri(coreOnboardBaseUrl.concat(CoreAPIConstants.CUSTOMER_DELINK))
				.bodyValue(delinkHistory).retrieve().bodyToMono(ResponseDTO.class).block();

	}
}
