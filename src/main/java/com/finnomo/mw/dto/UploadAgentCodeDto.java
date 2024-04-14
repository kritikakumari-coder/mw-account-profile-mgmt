package com.finnomo.mw.dto;

import javax.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class UploadAgentCodeDto {

	@NotNull
	@Schema(description = "file to be uploaded in .csv format")
	private MultipartFile file;

	@NotNull
	@Schema(description = "file contains header or not")
	private Boolean isHeader;

}
