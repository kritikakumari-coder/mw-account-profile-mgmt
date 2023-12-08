package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The Class TicketCategoryInfoEntity.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketCategoryInfo {

	
	private Long ticketCategoryId;

	private String ticketCategoryDetails;
	
	private String ticketCategoryDescription;

	private Long ticketParentCategoryId;

	private String suggestion;

	private String language;

	private String categoryChannel;

	private String categoryType;

	@JsonIgnore
	private List<String> accessRightName;
	
	@JsonIgnore
	private List<TicketCategoryInfo> ticketCategoryInfoEntity;

}
