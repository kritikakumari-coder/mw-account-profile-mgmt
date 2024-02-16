package com.finnomo.mw.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TemporaryImagesDTO {
	
	private String customerId;
	private String imageType;
	private String resourcePath;
	private String referenceId;
	private String otherReferenceId;
	private String fileType;
	private Boolean isActive;
	private Timestamp creationTimestamp;
	private Timestamp updationTimestamp;
	
}
