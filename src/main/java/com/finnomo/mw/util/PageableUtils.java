package com.finnomo.mw.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.PaginationDataObject;


@Service
public class PageableUtils {

	private static final Logger log = LoggerFactory.getLogger("API_Log");
	
	public PaginationDataObject createPaginationDataObj(Page<?> pages) {
		try {
			log.info("Creating pagination data");
			return PaginationDataObject.builder().pageData(pages.getPageable())
					.totalElements(pages.getTotalElements()).totalPages(pages.getTotalPages())
					.build();
		}catch (Exception e) {
			log.error("error while creating pagination Data: {}", e.getMessage());
			return null;
		}
	}
}
