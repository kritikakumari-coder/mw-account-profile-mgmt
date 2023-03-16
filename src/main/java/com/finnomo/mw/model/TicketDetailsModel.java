package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.TicketStatus;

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
//@Entity
//@Table(name = "ticket_details")
public class TicketDetailsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Ticket_Sequence")
	@SequenceGenerator(name = "id_Ticket_Sequence", sequenceName = "ID_SEQ")
	@Column(name = "id")
	private Long id;

	@Column(name = "customer_id")
	private Long customerId;

	@Column(name = "ticket_number")
	private Long ticketNumber;

	@Column(name = "ticket_category")
	private String ticketCategory;

	@Enumerated(EnumType.STRING)
	@Column(name = "ticket_status")
	private TicketStatus ticketStatus;

	@Column(name = "agent_level_data_id")
	private Long agentLevelDataId;

	@Column(name = "module_name")
	private String moduleName;

	@Column(name = "reference_name")
	private String referenceName;

	@Column(name = "reference_id")
	private Long referenceId;
	
	@Column(name ="ticket_data")
	private String ticketData;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_timestamp", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
	Timestamp updateTimestamp;
}
