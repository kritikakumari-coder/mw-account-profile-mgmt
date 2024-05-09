/**
 * 
 */
package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.JourneyCustomerIdMapping.JourneyStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class JourneyCodeSearchDTO {

	private String journeyCode;

	private Long customerId;
	
	private JourneyStatus status;
	
	private List<Long> customerIds;
	
}
