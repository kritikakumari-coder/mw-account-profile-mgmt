/**
 * 
 */
package com.finnomo.mw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sandeep4.chauhan
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class EmailDto {
	@Schema(description = "This is customer id field")
	private Long customerId;
	@Schema(description = "This is email field")
	private String email;
	@Schema(description = "This is mobile field")
	private String mobile;
}
