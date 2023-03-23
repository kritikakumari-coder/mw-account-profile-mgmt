package com.finnomo.mw.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketAttachmentDTO implements Serializable {

	private static final long serialVersionUID = 8681288748101983475L;

	private String attachmentFileName;
	private String attachmentCategory;
	private String fileContent;
	private String attachmentType;
}