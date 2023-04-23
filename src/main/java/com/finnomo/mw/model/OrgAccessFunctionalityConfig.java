/**
 * 
 */
package com.finnomo.mw.model;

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

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.finnomo.mw.enums.TicketStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shiv1.pandey
 *
 */
@Entity
@Table(name = "mw_org_access_functionality_config")
@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class OrgAccessFunctionalityConfig {
	

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "org_access_config_id_seq")
	@SequenceGenerator(name = "org_access_config_id_seq", sequenceName = "ORG_ACCESS_CONFIG_ID_SEQ", allocationSize = 1)
	@Column(name = "id", nullable = false)
	private Long id;
	
	@Column(name = "organization_code", nullable = true)
	private Long organizationCode;

	@Column(name = "is_active", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isActive;
	
	@Column(name = "agent_id", nullable = true)
	private Long agentId;
	
	@Column(name = "ticket_id", nullable = true)
	private Long ticketId;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "ticket_status", nullable = true)
	private TicketStatus ticketStatus;
	
	@Column(name = "cash_in", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean cashIn;
	
	@Column(name = "cash_out", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean cashOut;
	
	@Column(name = "org_registration", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean organizationRegistration;
	
	@Column(name = "cust_registration", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean customerRegistration;
	
	@Column(name = "digital_capabilities", nullable = false, columnDefinition = "NUMBER(3, 0) DEFAULT 0", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean digitalCapabilities;
	
	@CreationTimestamp
	@Column(name = "creation_date_time", nullable = false)
	Timestamp creationDateTime;

	@UpdateTimestamp
	@Column(name = "updated_date_time")
	Timestamp updatedDateTime;
}
