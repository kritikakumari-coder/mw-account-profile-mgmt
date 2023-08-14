/**
 * 
 */
package com.finnomo.mw.dto;

import java.sql.Date;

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
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WpsConsentDTO {

	private Long id;
	private Long customerId;
	private String mobile;
	private String removedBy;
	private String status;
	private String referanceId;
	private Date lastUpdatedDateTime;
	
}
