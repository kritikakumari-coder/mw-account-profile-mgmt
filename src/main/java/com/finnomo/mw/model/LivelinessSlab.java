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

import com.finnomo.mw.enums.ResidentIdType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "mw_liveliness_slab_config")
@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LivelinessSlab implements Serializable {
	/**
	* 
	*/
	private static final long serialVersionUID = -3337739106347486380L;

	public enum ModuleName {
		REGISTRATION, FORGET_PASSWORD, RESUBMIT_KYC, ONLINE_VERIFICATION
	}

	public enum FeatureName {
		FACE_MATCH, LIVELINESS, OCRVALUE
	}

	public enum Slab {
		SLAB1, SLAB2, SLAB3, SLAB4
	}

	@Id
	@Column(name = "id", nullable = false, unique = true)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "module_name")
	private ModuleName moduleName;

	@Enumerated(EnumType.STRING)
	@Column(name = "id_type")
	private ResidentIdType idType;

	@Enumerated(EnumType.STRING)
	@Column(name = "feature_name")
	private FeatureName featureName;

	@Enumerated(EnumType.STRING)
	@Column(name = "slab")
	private Slab slab;

	@Column(name = "slab_start")
	private Double slabStart;

	@Column(name = "slab_end")
	private Double slabEnd;

	@Column(name = "create_timestamp")
	private Timestamp createTimestamp;

	@Column(name = "update_timestamp")
	private Timestamp updateTimestamp;

}
