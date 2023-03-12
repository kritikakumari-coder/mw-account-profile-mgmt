package com.finnomo.mw.dto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ResidentIdType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdDetail implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3211851642260698578L;

	@NotNull
	@NotBlank
	@NotEmpty
	private ResidentIdType idType;

	@NotNull
	@NotBlank
	@NotEmpty
	private String idNumber;

	@NotNull
	private Long idExpiry;

	private String visaNumber;

	private Long visaExpiry;

}