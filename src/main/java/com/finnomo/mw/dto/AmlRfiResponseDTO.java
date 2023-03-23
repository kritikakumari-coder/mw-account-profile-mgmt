/**
 * 
 */
package com.finnomo.mw.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shiv1.pandey
 *
 */
@Getter
@Setter
@Builder
public class AmlRfiResponseDTO {

	List<AmlRfiResponseDataDTO> amlRfiResponseList;
}
