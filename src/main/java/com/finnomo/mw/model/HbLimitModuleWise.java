package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mw_qcb_hb_limit_module_wise")
public class HbLimitModuleWise {

	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
	@Column(name = "id")
	private Long id;
	
	@Column(name="module_name")
	private String moduleName;

	@Column(name="hb_limit")
	private Integer hbLimit;
		
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
