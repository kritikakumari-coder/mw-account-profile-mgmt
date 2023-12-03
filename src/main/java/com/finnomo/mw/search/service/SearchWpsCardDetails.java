package com.finnomo.mw.search.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchAvailableCardsDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.WpsCardDetailsModel;
import com.finnomo.mw.repo.WpsCardDetailsRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SearchWpsCardDetails implements SearchUserService{

	private WpsCardDetailsRepository wpsCardDetailsRepository;
	
	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		Long requestId = null;
		List<WpsCardDetailsModel> cardList = null;
		List<FetchAvailableCardsDTO> responseList = null;
		try {
			requestId = Utility.getRequestId(request);
			cardList = wpsCardDetailsRepository.findAllByCustomerId(profile.getCustomerId());
			responseList = cardList.stream().map(this::getAvailableCardsDTO).collect(Collectors.toList());
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			log.info("Searching wps card details for cust/orgid : {} completed",profile.getCustomerId());
			organizationSearchMasterDataObject.setWpsCardDetails(responseList);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX_EXCEPTION + " {}", "getWpsCardDetails", requestId, profile.getCustomerId(),
					e.getMessage());
		}
	}
	
	private FetchAvailableCardsDTO getAvailableCardsDTO(WpsCardDetailsModel card) {
		FetchAvailableCardsDTO cardDTO = new FetchAvailableCardsDTO();
		cardDTO.setMaskedCardNo(card.getMaskedCardNo());
		cardDTO.setKitNo(card.getKitNo());
		cardDTO.setActivationStatus(card.getActivationStatus());
		cardDTO.setCardType(card.getCardType());
		cardDTO.setStatus(card.getStatus());
		return cardDTO;
	}

}
