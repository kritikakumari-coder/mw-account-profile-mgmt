package com.finnomo.mw.dto;

import java.util.List;

import com.finnomo.mw.model.CustomerRFIFields.RFIField;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchRFIResponseDto {
	
	private List<RFIField> fields;
	private Boolean isRfiRequired;
	private String rfiMessage;

}
