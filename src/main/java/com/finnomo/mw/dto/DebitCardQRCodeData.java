/**
 * 
 */
package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DebitCardQRCodeData {
	private String kitNo;
	private String tncPGUrl;
	private String maskedCardNo;
	private String cardEnding;
}
