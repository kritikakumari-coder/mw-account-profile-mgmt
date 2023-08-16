package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.QrCoreDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class QrCodeRepository {

	@Value("${core.profile.url}")
	private String profileURI;
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;
	
	public static final String QR_CODE_VAL = "qrCodeVal";
	private static final String CREATED_DATE_TIME = "createdDateTime";

	public QrCoreDTO findFirstByQrCodeValOrderByCreatedDateTimeDesc(String qrCodeVal) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(QR_CODE_VAL, qrCodeVal, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.GET_QR, criterias,
				Utility.getSortParam(CREATED_DATE_TIME, Direction.DESC));

		return webClient.getFirstInstance(responseDto, QrCoreDTO.class);

	}
}
