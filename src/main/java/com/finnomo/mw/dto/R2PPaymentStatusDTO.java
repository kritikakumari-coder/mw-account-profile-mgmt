package com.finnomo.mw.dto;


import lombok.Data;

@Data
public class R2PPaymentStatusDTO {

	private boolean isAllowed;
	private String message;

}