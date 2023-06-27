package com.finnomo.mw.service;


import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.repo.RegulatoryRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.utils.GenericSpecification;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RegulatoryRequestService {

	@Autowired
	RegulatoryRepository regulatoryRepository;
	
	@Autowired
	ResponseDTOBuilder responseDTOBuilder;
	
	@Transactional(readOnly = true)
	public ResponseDTO getDetails(List<SearchCriteria> criteria, HttpServletRequest request, Pageable pageable) {
		List<RegulatoryRequest> regulatoryRequest = null;
		Object data = null;
		try {
			log.info("Fetching regulatory request");
			Specification<RegulatoryRequest> specification = buildSpecification(criteria);

			int size = pageable.getPageSize();
			if (size == 1) {

				Sort sort = pageable.getSort();
				if (sort.isUnsorted()) {
					regulatoryRequest = regulatoryRepository.findAll(specification);

				} else {
					regulatoryRequest = regulatoryRepository.findAll(specification, sort);

				}
				if (regulatoryRequest.isEmpty()) {
					return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);				}
				data = regulatoryRequest;
			} else {
				Page<RegulatoryRequest> page = regulatoryRepository.findAll(specification, pageable);
				data = page.getContent();
			}

			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE,data);
		} catch (Exception e) {
			log.error("Unable to fetch data: ",e);
		}
		return null;
	}

	private Specification<RegulatoryRequest> buildSpecification(List<SearchCriteria> params) {
		Function<SearchCriteria, Specification<RegulatoryRequest>> converter = GenericSpecification::new;
		final List<Specification<RegulatoryRequest>> specs = params.stream().map(converter)
				.collect(Collectors.toCollection(ArrayList::new));
		Specification<RegulatoryRequest> result = specs.get(0);

		for (int idx = 1; idx < specs.size(); idx++) {
			result = params.get(idx).isOrPredicate() ? Specification.where(result).or(specs.get(idx))
					: Specification.where(result).and(specs.get(idx));
		}

		return result;
	}


}
