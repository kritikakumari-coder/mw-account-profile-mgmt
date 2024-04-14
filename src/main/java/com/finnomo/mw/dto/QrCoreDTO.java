package com.finnomo.mw.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.QrStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QrCoreDTO implements Serializable {

	private static final long serialVersionUID = -6799391340018357841L;
	private Long qrCodeId;
	private String qrCodeVal;
	private QrStatus qrCodeStatus;
	private Long customerId;
	private Timestamp createdDateTime;
	private Timestamp updatedDateTime;


}

