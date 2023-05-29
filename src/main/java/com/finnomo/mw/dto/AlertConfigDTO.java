/**
 * 
 */
package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.WalletType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiv1.pandey
 *
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class AlertConfigDTO {

	private Long lowBalanceAlertId;

	private Long walletId;

	private WalletType walletType;

	private Double minAmount;

	private String alertSubject;

	private String alertTo;

	private String alertCC;

	private String alertBody;

	private String alertSignature;

	private Boolean isActive;

	Timestamp updatedTimestamp;

}
