/**
 * 
 */
package com.finnomo.mw.dto;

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
@ToString
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetCustomerHistoryRespDTO {

	private String name;
	private String mobile;
	private String acountStatus;
	private Long customerRegistrationDate;
}
