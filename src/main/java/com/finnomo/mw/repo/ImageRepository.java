package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ImageType;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Service
public class ImageRepository {

	@Autowired
	private WebClientUtility webClient;

	private static final String CUSTOMER_ID = "customerId";
	private static final String IS_ENABLED = "isEnabled";
	private static final String IS_DELETED = "isDeleted";
	private static final String IMAGE_ID = "imageId";
	private static final String IMAGE_TYPE = "imageType";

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

	public ImageDTO findFirstByCustomerIdAndImageType(Long customerId, ImageType type) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IMAGE_TYPE, type, SearchOperation.EQUAL),
				new SearchCriteria(IS_ENABLED, true, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.IMAGES, criterias, null);
		return webClient.getFirstInstance(responseDTO, ImageDTO.class);
	}

	public List<ImageDTO> findByCustomerIdAndImageTypeIn(Long customerId, List<ImageType> types) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IMAGE_TYPE, types, SearchOperation.IN),
				new SearchCriteria(IS_ENABLED, true, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.IMAGES, criterias, null);
		return webClient.getInstances(responseDTO, ImageDTO.class);
	}

	public List<ImageDTO> findAllByImageIdsAndIsEnabled(List<String> attachmentImageIds, boolean isActive) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(IMAGE_ID,
				attachmentImageIds.stream().map(Long::valueOf).collect(Collectors.toList()), SearchOperation.IN),
				new SearchCriteria(IS_ENABLED, isActive, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.IMAGES, criterias, null);

		return webClient.getInstances(responseDTO, ImageDTO.class);
	}
}