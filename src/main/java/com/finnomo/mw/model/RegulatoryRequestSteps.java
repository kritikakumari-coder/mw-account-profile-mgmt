package com.finnomo.mw.model;

import java.io.Serializable;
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
import com.finnomo.mw.enums.RequestType;
import com.finnomo.mw.enums.ThirdPartyStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mw_regulatory_request_steps")
public class RegulatoryRequestSteps implements Serializable{

	private static final long serialVersionUID = 308097611482395343L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq")
	@SequenceGenerator(name = "id_seq", sequenceName = "id_seq")
	@Column(name = "id")
	private Long id;
	
    @Column(name="mw_regulatory_request_id")
    private Long mwRegulatoryRequest;
	
	@Column(name = "request_Details_Id")
	private Long requestDetailsId;
	
	@Column(name = "request_Type")
	private RequestType requestType;

	@Column(name = "status")
	private ThirdPartyStatus status;
	
	@Column(name = "message")
	private String message;
	
	@JsonIgnore
	@Column(name = "creation_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp creationTimestamp;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
