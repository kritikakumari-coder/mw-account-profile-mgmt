package com.finnomo.mw.search.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.SearchRFIResponseDto;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserRFI implements SearchUserService {

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("finding rfi fields for customerId: {}", profile.getCustomerId());
		List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
				.findAllByCustomerIdAndIsActive(profile.getCustomerId(), true);
		rfiFields = rfiFields.stream().filter(f -> f.getRfiFieldValue() == null).collect(Collectors.toList());
		SearchRFIResponseDto rfiResponseDto = new SearchRFIResponseDto(null, Boolean.FALSE);
		if (CollectionUtils.isNotEmpty(rfiFields)) {
			log.info("null rfi fields found for customerId: {}", profile.getCustomerId());
			rfiResponseDto
					.setFields(rfiFields.stream().map(CustomerRFIFields::getRfiFieldName).collect(Collectors.toList()));
			rfiResponseDto.setIsRfiRequired(Boolean.TRUE);
		}

		masterData.setRfiResponseDto(rfiResponseDto);
		log.info("RFI setted for customerId: ", profile.getCustomerId());
	}

}
