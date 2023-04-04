package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class ImageRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String CUSTOMER_ID = "customerProfile.customerId";
	private static final String IS_ENABLED = "isEnabled";
	private static final String IS_DELETED = "isDeleted";
	private static final String IMAGE_ID = "imageId";

	public List<ImageDTO> findAllByCustomerIdAndActive(Long customerId, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ENABLED, isActive, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, !isActive, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.IMAGES, criterias, null);

		return webClient.getInstances(responseDTO, ImageDTO.class);
	}

	public ImageDTO findByImageId(Long imageId) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(IMAGE_ID, imageId, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.IMAGES, criterias, null);

		return webClient.getFirstInstance(responseDTO, ImageDTO.class);
	}
}