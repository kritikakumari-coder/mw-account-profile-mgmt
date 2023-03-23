package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.ImageType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImageDTO {

	@JsonProperty(value = "imageId")
	private Long imageId;

	@JsonProperty(value = "imageType")
	private ImageType imageType;

	@JsonProperty(value = "fileType")
	private String fileType;

	@JsonProperty(value = "isEnabled")
	private Boolean isEnabled;

	@JsonProperty(value = "signatoryId")
	private String signatoryId;

	@JsonProperty(value = "resourcePath")
	private String resourcePath;

	@JsonProperty(value = "userDetailId")
	private String userDetailId;

	@JsonProperty("customerId")
	private Long customerId;

}
