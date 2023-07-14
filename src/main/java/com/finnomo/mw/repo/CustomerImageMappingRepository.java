package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerImageMapping;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author sagar.kalra
 */

@Service
public class CustomerImageMappingRepository {

	@Autowired
	private WebClientUtility webClient;
	private static final String URL = CoreAPIConstants.CUSTOMER_IMAGE_MAPPING;

	public ResponseDTO save(List<CustomerImageMapping> customerImagesList) {
		return webClient.saveCore(URL, customerImagesList);
	}

}