/**
 * 
 */
package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Data;

/**
 * @author shiv1.pandey
 *
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DefaultAccessRights {

	private Long id;

	private String given;

	private String makerChecker;

	private String rightName;

	private String rightParent;

	private String userType;
}
