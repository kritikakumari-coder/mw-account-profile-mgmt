package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.WalletType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mw_alert_config")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertConfig implements Serializable {
	private static final long serialVersionUID = 4355288173469028888L;
	@Id
	@Column(name = "alert_config_id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "alert_config_id_Sequence")
	@SequenceGenerator(name = "alert_config_id_Sequence", sequenceName = "ID_SEQ")
	private Long lowBalanceAlertId;

	@Column(name = "wallet_id", nullable = false, unique = true)
	private Long walletId;

	@Enumerated(EnumType.STRING)
	@Column(name = "wallet_type")
	private WalletType walletType;

	@Column(name = "min_amount", nullable = false)
	private Double minAmount;

	@Column(name = "alert_subject", nullable = false)
	private String alertSubject;

	@Column(name = "alert_to", nullable = false)
	private String alertTo;

	@Column(name = "alert_CC", nullable = false)
	private String alertCC;

	@Column(name = "alert_body", nullable = false)
	private String alertBody;

	@Column(name = "alert_signature", nullable = false)
	private String alertSignature;

	@Column(name = "is_active")
	private Boolean isActive;

	@UpdateTimestamp
	@Column(name = "updated_timestamp", nullable = false)
	Timestamp updatedTimestamp;
	
}
