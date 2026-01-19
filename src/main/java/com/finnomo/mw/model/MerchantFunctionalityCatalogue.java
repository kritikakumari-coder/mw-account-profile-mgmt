package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mw_merchant_functionality_catelogue")
@Builder(toBuilder = true)
public class MerchantFunctionalityCatalogue {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ_SOAP")
	@Column(name = "id")
	private Long id;

	@Column(name = "org_type", nullable = false)
	private String orgType;

	@Column(name = "org_sub_type", nullable = false)
	private String orgSubType;

	@Column(name = "functionality", nullable = false)
	private String functionality;

	@Column(name = "is_enabled")
	private Boolean isEnabled;

	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	private Timestamp createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at")
	private Timestamp updatedAt;
}
