package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ImageType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImageResponseDTO {

	
	private String fileType;
	
	private ImageType imageType;
	
	private String imageValue;
}
