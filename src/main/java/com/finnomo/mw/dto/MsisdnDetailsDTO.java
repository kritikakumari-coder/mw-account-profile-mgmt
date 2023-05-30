package com.finnomo.mw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class MsisdnDetailsDTO {

	@Schema(description = "This is txn code field")
	private String txnCode;
}