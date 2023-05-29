package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.exception.WebClientException;
import com.finnomo.mw.model.CustomerImageMapping;
import com.finnomo.mw.repo.CustomerImageMappingRepository;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class ImageService {

	@Autowired
	private ImageRepository imageRepository;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	@Autowired
	private CustomerImageMappingRepository customerImageMappingRepository;

	public List<ImageDTO> validateImages(List<String> imageIds) {
		if (CollectionUtils.isEmpty(imageIds))
			throw new ValidationException(ResponseCodeConstant.PROVIDE_IMAGES);

		log.info(ApplicationConstants.LOG_PREFIX + "Inside validateImages");
		List<ImageDTO> imagesList = imageRepository.findAllByImageIdsAndIsEnabled(imageIds, true);
		if (imagesList.size() != imageIds.size())
			ValidatorUtility.isNotNull(null, ResponseCodeConstant.ATTACHMENT_IMAGE_DOESNT_EXISTS);
		log.info(ApplicationConstants.LOG_PREFIX + "validateImages ran successfully");
		return imagesList;
	}

	public ResponseDTO saveCustomerImages(Long customerId, List<String> images) {
		if (CollectionUtils.isEmpty(images))
			return responseDTOBuilder.build(ResponseCodeConstant.PROVIDE_IMAGES);
		log.info(ApplicationConstants.LOG_PREFIX + "Inside saveCustomerImages", customerId);
		List<CustomerImageMapping> customerImageList = new ArrayList<>();
		for (String imageId : images) {
			customerImageList.add(
					CustomerImageMapping.builder().imageId(Long.parseLong(imageId)).customerId(customerId).build());
		}
		return customerImageMappingRepository.save(customerImageList);
	}

	public List<ImageDTO> validateAndMapImages(List<String> imageIds, Long customerId) {
		List<ImageDTO> imagesList = imageRepository.findAllByImageIdsAndIsEnabled(imageIds, true);
		if (imagesList.size() != imageIds.size())
			ValidatorUtility.isNotNull(null, ResponseCodeConstant.ATTACHMENT_IMAGE_DOESNT_EXISTS);
		log.info("images validated");
		List<CustomerImageMapping> customerImageList = imageIds.stream().map(imageId -> CustomerImageMapping.builder()
				.imageId(Long.parseLong(imageId)).customerId(customerId).build()).collect(Collectors.toList());
		ResponseDTO responseDTO = customerImageMappingRepository.save(customerImageList);
		if (responseDTO.getStatusCode() < ResponseCodeConstant.SUCCESS_CODE) {
			log.info("error message validateAndMapImages: {}", responseDTO.getMessage());
			throw new WebClientException(responseDTO.getMessage());
		}
		return imagesList;
	}

}
