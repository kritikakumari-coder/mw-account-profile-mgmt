package com.finnomo.mw.model;

import java.sql.Timestamp;

import com.finnomo.mw.dto.RidDetailsDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
@NoArgsConstructor
public class ServiceResponseAndDataModel {

	private String reasonCode;/* SUCCESS CODE : 0000 */
	private String message;
	private String correlation;
	private String status;
	private RidDetailsDTO ridDetails;
	private Timestamp apiRequestdateTime;
	private Timestamp apiResponsedateTime;

}