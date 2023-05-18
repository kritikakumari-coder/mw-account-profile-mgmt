package com.finnomo.mw.search.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.SearchRFIResponseDto;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchRfiService {

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;

	public SearchRFIResponseDto getRfiDetails(@Valid Long id) {
		SearchRFIResponseDto searchRFIResponseDto = new SearchRFIResponseDto(null, Boolean.FALSE, null);
		log.info("getRfiDetails for id: {}", id);
		List<CustomerRFIFields> fields = customerRFIFieldsRepository
				.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(id, true);

		log.info("getRfiDetails for id: {}, fields: {}", id, fields);

		if (CollectionUtils.isNotEmpty(fields)) {
			log.info("getRfiDetails for id: {}, fields size: {}", id, fields.size());
			searchRFIResponseDto
					.setFields(fields.stream().map(CustomerRFIFields::getRfiFieldName).collect(Collectors.toList()));
			searchRFIResponseDto.setIsRfiRequired(Boolean.TRUE);
		}

		return searchRFIResponseDto;
	}

}
