package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.MWWebCallUrls;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.FetchAvailableCardsDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SearchCardDetails implements SearchUserService{
	
	@Autowired
	private WebClientUtility webClientUtility;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		try {
			ResponseDTO mwCallResponse = webClientUtility.callMwViaGetAPI(MWBaseUrlType.WPS,
					MWWebCallUrls.FETCH_WPS_CARD_DETAILS + profile.getCustomerId(), null);
			if (mwCallResponse == null || mwCallResponse.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE
					|| mwCallResponse.getData() == null) {
				log.info("No valid cardDetails found for CustomerId :: {}. MW call response :: {}", profile.getCustomerId(),
						mwCallResponse);
			}else {
				List<FetchAvailableCardsDTO> fetchAvailableCardsList = webClientUtility.getInstances(mwCallResponse,
						FetchAvailableCardsDTO.class);
				log.info("fetchAvailableCardsList for CustomerId :: {} as :: {}", profile.getCustomerId(),
						fetchAvailableCardsList);
				CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
						.getCustomerMasterDataObject(masterData);
				customerSearchMasterDataObject.setCardDetails(fetchAvailableCardsList);
			}
		}catch(Exception e) {
			log.info("Error while fetching cardDetails for CustomerId :: {}. Error :: {}", profile.getCustomerId(),
					e.getMessage());
		}
		
	}

}
