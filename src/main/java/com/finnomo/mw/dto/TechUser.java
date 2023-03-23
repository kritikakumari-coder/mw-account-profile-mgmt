package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechUser {
	private Integer techUserId;
	private String techUserName;
	private String techUserEmail;
	private String techUserContactNo;
	private String techUserType;

}